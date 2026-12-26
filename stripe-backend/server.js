'use strict';

const http = require('node:http');
const { URL } = require('node:url');
const Stripe = require('stripe');

const PORT = Number(process.env.PORT || 8080);
const STRIPE_SECRET_KEY = (process.env.STRIPE_SECRET_KEY || '').trim();
const PUBLIC_BASE_URL = (process.env.PUBLIC_BASE_URL || '').trim().replace(/\/+$/, '');

if (!STRIPE_SECRET_KEY) {
  console.warn('[stripe-backend] Warning: STRIPE_SECRET_KEY is not set yet.');
}

const stripe = STRIPE_SECRET_KEY ? new Stripe(STRIPE_SECRET_KEY) : null;

const PLANS = {
  pro_annual: {
    name: 'Kukina Gym Pro (Anual)',
    unitAmount: 12900,
    currency: 'usd',
    interval: 'year',
    planKey: 'pro',
  },
  pro_monthly: {
    name: 'Kukina Gym Pro (Mensal)',
    unitAmount: 1799,
    currency: 'usd',
    interval: 'month',
    planKey: 'pro',
  },
  trainer_monthly: {
    name: 'Kukina Gym Personal Trainer (Mensal)',
    unitAmount: 3999,
    currency: 'usd',
    interval: 'month',
    planKey: 'trainer',
  },
};

function sendJson(res, statusCode, data) {
  const payload = JSON.stringify(data);
  res.writeHead(statusCode, {
    'Content-Type': 'application/json; charset=utf-8',
    'Cache-Control': 'no-store',
  });
  res.end(payload);
}

function escapeHtml(value) {
  return String(value || '')
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}

function resolvePublicBase(req) {
  if (PUBLIC_BASE_URL) return PUBLIC_BASE_URL;
  const proto = req.headers['x-forwarded-proto'] || 'https';
  const host = req.headers['x-forwarded-host'] || req.headers.host || `localhost:${PORT}`;
  return `${proto}://${host}`;
}

function readJsonBody(req) {
  return new Promise((resolve, reject) => {
    let raw = '';
    req.on('data', (chunk) => {
      raw += chunk;
      if (raw.length > 64 * 1024) reject(new Error('Body too large'));
    });
    req.on('end', () => {
      try {
        resolve(raw ? JSON.parse(raw) : {});
      } catch (err) {
        reject(err);
      }
    });
    req.on('error', reject);
  });
}

const server = http.createServer(async (req, res) => {
  try {
    const reqUrl = new URL(req.url || '/', 'http://localhost');

    if (req.method === 'GET' && reqUrl.pathname === '/health') {
      return sendJson(res, 200, { ok: true, configured: Boolean(stripe) });
    }

    if (req.method === 'POST' && reqUrl.pathname === '/create-checkout-session') {
      if (!stripe) {
        return sendJson(res, 503, { error: 'STRIPE_SECRET_KEY missing on server' });
      }
      const body = await readJsonBody(req);
      const rawPlan = body.planKey === 'trainer' ? 'trainer' : 'pro';
      const annual = Boolean(body.annual);
      const planSpec =
        rawPlan === 'trainer'
          ? PLANS.trainer_monthly
          : annual
            ? PLANS.pro_annual
            : PLANS.pro_monthly;

      const base = resolvePublicBase(req);
      const successUrl =
        typeof body.successUrl === 'string' && body.successUrl.startsWith('https://')
          ? body.successUrl
          : `${base}/stripe-return?status=success&plan=${planSpec.planKey}&session_id={CHECKOUT_SESSION_ID}`;
      const cancelUrl =
        typeof body.cancelUrl === 'string' && body.cancelUrl.startsWith('https://')
          ? body.cancelUrl
          : `${base}/stripe-return?status=cancel&plan=${planSpec.planKey}`;

      const session = await stripe.checkout.sessions.create({
        mode: 'subscription',
        line_items: [
          {
            price_data: {
              currency: planSpec.currency,
              product_data: { name: planSpec.name },
              unit_amount: planSpec.unitAmount,
              recurring: { interval: planSpec.interval },
            },
            quantity: 1,
          },
        ],
        customer_email:
          typeof body.customerEmail === 'string' && body.customerEmail.includes('@')
            ? body.customerEmail.trim()
            : undefined,
        client_reference_id:
          typeof body.clientReferenceId === 'string' ? body.clientReferenceId.slice(0, 128) : undefined,
        metadata: { planKey: planSpec.planKey, annual: String(annual) },
        success_url: successUrl,
        cancel_url: cancelUrl,
      });

      return sendJson(res, 200, {
        checkoutUrl: session.url,
        sessionId: session.id,
      });
    }

    if (req.method === 'GET' && reqUrl.pathname === '/verify-checkout-session') {
      if (!stripe) {
        return sendJson(res, 503, { error: 'STRIPE_SECRET_KEY missing on server' });
      }
      const sessionId = (reqUrl.searchParams.get('session_id') || '').trim();
      if (!sessionId) {
        return sendJson(res, 400, { error: 'session_id is required' });
      }
      const session = await stripe.checkout.sessions.retrieve(sessionId);
      const paid =
        session.payment_status === 'paid' ||
        session.status === 'complete';
      return sendJson(res, 200, {
        paid,
        status: session.status,
        paymentStatus: session.payment_status,
        planKey: (session.metadata && session.metadata.planKey) || 'pro',
        sessionId: session.id,
      });
    }

    if (req.method === 'GET' && reqUrl.pathname === '/stripe-return') {
      const status = reqUrl.searchParams.get('status') || 'success';
      const plan = reqUrl.searchParams.get('plan') || 'pro';
      const sessionId = reqUrl.searchParams.get('session_id') || '';
      const appUri = new URL('kukinagym://stripe-return');
      appUri.searchParams.set('status', status);
      appUri.searchParams.set('plan', plan);
      if (sessionId) appUri.searchParams.set('session_id', sessionId);
      const deepLink = appUri.toString();
      const safeHref = escapeHtml(deepLink);
      const headline =
        status === 'cancel' ? 'Pagamento cancelado' : 'Pagamento registado!';
      const detail =
        status === 'cancel'
          ? 'A voltar para a aplicação Kukina Gym...'
          : 'A abrir a aplicação Kukina Gym para confirmar e ativar o teu plano...';

      res.writeHead(200, { 'Content-Type': 'text/html; charset=utf-8', 'Cache-Control': 'no-store' });
      res.end(`<!DOCTYPE html>
<html lang="pt">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0" />
  <title>Kukina Gym — Retorno Stripe</title>
  <style>
    body { margin:0; font-family:-apple-system,BlinkMacSystemFont,"Segoe UI",Roboto,sans-serif; background:#111214; color:#faf9f7; display:flex; align-items:center; justify-content:center; min-height:100vh; padding:24px; text-align:center; }
    .card { max-width:420px; background:#1b1d21; border:1px solid #2e3239; border-radius:20px; padding:28px 24px; }
    h1 { margin:0 0 8px; font-size:22px; }
    p { color:#a1a7b3; font-size:15px; margin:0 0 20px; }
    a.btn { display:inline-block; padding:14px 22px; border-radius:14px; background:#f97316; color:#fff; font-weight:700; text-decoration:none; }
  </style>
</head>
<body>
  <div class="card">
    <h1>${headline}</h1>
    <p>${detail}</p>
    <a class="btn" href="${safeHref}">Voltar para Kukina Gym</a>
  </div>
  <script>
    setTimeout(function() { window.location.href = ${JSON.stringify(deepLink)}; }, 150);
  </script>
</body>
</html>`);
      return;
    }

    sendJson(res, 404, { error: 'Not found' });
  } catch (err) {
    console.error('[stripe-backend] error:', err);
    sendJson(res, 500, { error: err.message || 'Internal error' });
  }
});

server.listen(PORT, () => {
  console.log(`[stripe-backend] Listening on port ${PORT}`);
});
