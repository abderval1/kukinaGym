# Guia de Publicação Automática — Kukina Gym (GitHub → Google Play Store)

Este projeto já está preparado para **testar, compilar, assinar e enviar automaticamente** novas versões (`.aab`) para a **Google Play Store** sempre que enviares alterações para a branch `main` no GitHub.

---

## Resumo do que já foi preparado no projeto
- **Workflow automático**: `.github/workflows/deploy-playstore.yml` (envia para **Teste Interno** a cada push em `main`, e permite escolher `internal`, `alpha`, `beta` ou `production` manualmente no separador **Actions** do GitHub).
- **Versionamento automático**: `app/build.gradle.kts` aceita `APP_VERSION_CODE` e `APP_VERSION_NAME` automaticamente via GitHub Actions (evita erro de `versionCode` repetido na Play Store).
- **Regras de segurança**: `.gitignore` protege chaves `.jks`, `.keystore`, `.aab`, `.apk` e `play-service-account.json` contra envios acidentais.
- **Regras R8/ProGuard**: `app/proguard-rules.pro` configurado para Room, Moshi, Firebase e Credential Manager.
- **Conformidade Play Store**: Sem permissões amplas de armazenamento (usa `PickVisualMedia` e `FileProvider`), título com menos de 30 caracteres (`Kukina Gym`), ecrãs de Política de Privacidade, Termos de Uso, eliminação de conta no Perfil e questionário de saúde PAR-Q.
- **Backup limpo**: `backup_rules.xml` e `data_extraction_rules.xml` excluem `leancoach_prefs.xml` para que reinstalações comecem sempre no ecrã de Login.

---

## Passo 1 — Definir o Package Name definitivo (`applicationId`)
A Google Play **não aceita** `com.example`. Antes de enviar para a Play Store, no teu repositório local/GitHub:
1. Abre `app/build.gradle.kts` e altera **apenas** `applicationId`:
   ```kotlin
   applicationId = "com.kukinagym.app" // usa um identificador único teu
   ```
2. Abre `.github/workflows/deploy-playstore.yml` e coloca o **mesmo** valor em:
   ```yaml
   packageName: com.kukinagym.app
   ```
3. Se usares Firebase Auth/App Check na versão final, adiciona essa mesma app Android na consola do Firebase, descarrega o novo `app/google-services.json` e substitui o atual.
4. *(Opcional)* Se quiseres gerar também APK mais leve no futuro, configura `isMinifyEnabled = true` apenas depois de testar o bundle em Teste Interno.

> **Importante:** Não apagues nem alteres os blocos `signingConfigs` em `app/build.gradle.kts` — eles já estão ligados às variáveis de ambiente usadas pelo GitHub Actions.

---

## Passo 2 — Gerar a chave de assinatura (`my-upload-key.jks`)
Num terminal no teu computador (só se faz **uma vez** na vida da app):
```bash
keytool -genkey -v -keystore my-upload-key.jks \
  -keyalg RSA -keysize 2048 -validity 10000 -alias upload
```
Guarda o ficheiro `my-upload-key.jks` e as palavras-passe num local seguro (gestor de passwords/backup). **Nunca** o envies para o GitHub.

Converte o ficheiro para Base64 para colares nos *Secrets* do GitHub:
- **Linux / macOS**:
  ```bash
  base64 -i my-upload-key.jks | tr -d '\n' > keystore.b64.txt
  ```
- **Windows (PowerShell)**:
  ```powershell
  [Convert]::ToBase64String([IO.File]::ReadAllBytes("my-upload-key.jks")) | Set-Content keystore.b64.txt
  ```

---

## Passo 3 — Configurar os Secrets no GitHub (primeira parte)
No teu repositório GitHub, vai a **Settings → Secrets and variables → Actions → New repository secret** e cria:

| Nome do Secret | Valor |
|---|---|
| `KEYSTORE_BASE64` | Conteúdo completo de `keystore.b64.txt` |
| `STORE_PASSWORD` | Password do keystore escolhida no Passo 2 |
| `KEY_PASSWORD` | Password da chave `upload` escolhida no Passo 2 |
| `STRIPE_PUBLISHABLE_KEY` | *(Opcional)* Chave pública de pagamentos (nunca coloques chaves privadas `rk_live` ou `sk_live` na app Android!) |

Faz push para `main`. O GitHub Actions vai compilar, assinar e guardar o ficheiro **`app-release.aab`** em **Actions → (última execução) → Artifacts**.

---

## Passo 4 — Criar a app na Google Play Console e fazer o 1.º envio manual
A Google exige que o **primeiro** `.aab` seja enviado manualmente no painel:
1. Acede à [Google Play Console](https://play.google.com/console) e cria a conta de programador (taxa única de US$ 25).
2. Clica em **Criar app**: Nome `Kukina Gym`, Idioma padrão `Português`, Tipo `App`, Gratuita/Paga.
3. Ativa o **Play App Signing** (recomendado pela Google — protege a chave final).
4. Vai a **Testes → Teste interno → Criar nova versão** e carrega o ficheiro `app-release.aab` descarregado dos Artifacts do GitHub.
5. Preenche em **Conteúdo da app**:
   - **Política de Privacidade (grátis via GitHub Pages — já criada em `/docs`)**:
     1. No teu repositório GitHub, vai a **Settings → Pages**.
     2. Em *Build and deployment → Source*, escolhe **Deploy from a branch**, seleciona branch **`main`** e pasta **`/docs`**, e clica em **Save**.
     3. Em cerca de 1 minuto o link gratuito e permanente fica ativo:
        - Política de Privacidade: `https://SEU_USUARIO.github.io/SEU_REPOSITORIO/privacy.html`
        - Eliminação de Conta: `https://SEU_USUARIO.github.io/SEU_REPOSITORIO/delete-account.html`
        - Termos de Uso: `https://SEU_USUARIO.github.io/SEU_REPOSITORIO/terms.html`
   - **Eliminação de conta**: cola o link `.../delete-account.html` e informa o fluxo existente em *Perfil → Eliminar Conta e Dados*.
   - **Segurança dos dados (Data Safety)**: declara os dados recolhidos (email/nome, peso/medidas, fotos opcionais, histórico de treino).
   - **Saúde e Fitness**: seleciona *Atividade física e bem-estar*.
   - **Classificação indicativa**, **Público-alvo**, **Anúncios** (Não), **Acesso à app** (fornece a conta de avaliação já configurada: `usuario@email.com` / `usuario123`, que desbloqueia Aluno, Personal Trainer e Admin).
6. Preenche a **Ficha da Play Store** (descrição curta, completa, ícone 512×512, banner 1024×500 e capturas de ecrã de telemóvel).

---

## Passo 5 — Ligar o GitHub automaticamente à Play Store (API)
1. No [Google Cloud Console](https://console.cloud.google.com), ativa a API **Google Play Android Developer API**.
2. Em **IAM e Administrador → Contas de serviço**, cria uma conta de serviço (ex: `github-play-deploy`).
3. Dentro da conta de serviço → **Chaves → Adicionar chave → JSON** (descarrega o ficheiro `.json`).
4. Na **Google Play Console → Utilizadores e permissões → Convidar novos utilizadores**:
   - Cola o email da conta de serviço.
   - Dá permissão apenas à app **Kukina Gym**: *Ver informações da app*, *Gerir versões de teste* e *Gerir faixas de produção* (se quiseres publicar direto).
5. Volta ao GitHub (**Settings → Secrets and variables → Actions**) e cria o secret:
   - **`PLAY_SERVICE_ACCOUNT_JSON`** → cola todo o conteúdo do ficheiro `.json` (depois apaga o `.json` do disco).

---

## Passo 6 — Atualizações automáticas enquanto desenvolves
- **Push para `main`**: envia automaticamente uma nova versão para a faixa **Teste Interno** em poucos minutos (ideal para testar no telemóvel enquanto desenvolves).
- **Promover para Produção**: quando a versão estiver testada e aprovada, basta ir à Play Console → Teste interno → **Promover versão → Produção** (ou executar o workflow manualmente no GitHub em **Actions → Run workflow** e escolher `production`).
- **Nota para contas pessoais novas na Google Play:** A Google exige que mantenhas pelo menos **12 testadores inscritos no Teste Fechado durante 14 dias seguidos** antes de liberar o botão de **Produção**.
- **Nota de Segurança:** Nunca incluas chaves privadas (`rk_live_` / `sk_live_`) no código da app Android nem no GitHub. Processa sempre pagamentos recorrentes no servidor ou via **Google Play Billing** para conformidade com as políticas de assinaturas da Play Store.
