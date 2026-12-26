import { test, before, after } from 'node:test';
import assert from 'node:assert/strict';
import fs from 'node:fs';
import { createRequire } from 'node:module';

const require = createRequire(import.meta.url);
const {
  initializeTestEnvironment,
  assertSucceeds,
  assertFails
} = require('/usr/local/lib/node_modules/@firebase/rules-unit-testing');
const firebaseCompat = require('/usr/local/lib/node_modules/@firebase/rules-unit-testing/node_modules/firebase/compat/app').default;
require('/usr/local/lib/node_modules/@firebase/rules-unit-testing/node_modules/firebase/compat/firestore');

const PROJECT_ID = 'kukina-rules-test';
const DATABASE_ID = 'ai-studio-android-leancoac-699ac51b-b512-47e8-9719-4ce4a06a091f';

let testEnv;

before(async () => {
  const rules = fs.readFileSync('firestore.rules', 'utf8');
  testEnv = await initializeTestEnvironment({
    projectId: PROJECT_ID,
    firestore: {
      rules,
      host: '127.0.0.1',
      port: 8085
    }
  });
});

after(async () => {
  if (testEnv) await testEnv.cleanup();
});

test('unauthenticated read/write is denied', async () => {
  const db = testEnv.unauthenticatedContext().firestore(DATABASE_ID);
  await assertFails(db.collection('users').doc('alice').get());
  await assertFails(db.collection('users').doc('alice').set({
    uid: 'alice',
    email: 'alice@example.com',
    displayName: 'Alice',
    accountType: 'STUDENT',
    onboarded: false,
    updatedAt: firebaseCompat.firestore.FieldValue.serverTimestamp()
  }));
});

test('owner can create and read own student profile, non-admin cannot claim ADMIN', async () => {
  const aliceDb = testEnv.authenticatedContext('alice', {
    email: 'alice@example.com',
    email_verified: true
  }).firestore(DATABASE_ID);

  await assertSucceeds(aliceDb.collection('users').doc('alice').set({
    uid: 'alice',
    email: 'alice@example.com',
    displayName: 'Alice',
    accountType: 'STUDENT',
    onboarded: true,
    updatedAt: firebaseCompat.firestore.FieldValue.serverTimestamp()
  }));
  await assertSucceeds(aliceDb.collection('users').doc('alice').get());

  // Cannot escalate to ADMIN if not gugurai923@gmail.com
  await assertFails(aliceDb.collection('users').doc('alice').set({
    uid: 'alice',
    email: 'alice@example.com',
    displayName: 'Alice',
    accountType: 'ADMIN',
    onboarded: true,
    updatedAt: firebaseCompat.firestore.FieldValue.serverTimestamp()
  }));
});

test('verified system admin gugurai923@gmail.com can set ADMIN accountType and read users', async () => {
  const adminDb = testEnv.authenticatedContext('admin_uid', {
    email: 'gugurai923@gmail.com',
    email_verified: true
  }).firestore(DATABASE_ID);

  await assertSucceeds(adminDb.collection('users').doc('admin_uid').set({
    uid: 'admin_uid',
    email: 'gugurai923@gmail.com',
    displayName: 'Gustavo Admin',
    accountType: 'ADMIN',
    onboarded: true,
    updatedAt: firebaseCompat.firestore.FieldValue.serverTimestamp()
  }));
  await assertSucceeds(adminDb.collection('users').doc('alice').get());
});

test('cross-user read/write on subcollections is denied', async () => {
  const aliceDb = testEnv.authenticatedContext('alice', {
    email: 'alice@example.com',
    email_verified: true
  }).firestore(DATABASE_ID);
  const bobDb = testEnv.authenticatedContext('bob', {
    email: 'bob@example.com',
    email_verified: true
  }).firestore(DATABASE_ID);

  await assertSucceeds(
    aliceDb.collection('users').doc('alice').collection('workouts').doc('w1').set({
      uid: 'alice',
      dayTitle: 'Dia 1 - Força',
      durationMinutes: 42,
      completedAtLabel: 'Agora',
      createdAt: firebaseCompat.firestore.FieldValue.serverTimestamp()
    })
  );

  await assertFails(bobDb.collection('users').doc('alice').collection('workouts').doc('w1').get());
  await assertFails(bobDb.collection('users').doc('alice').collection('workouts').doc('w1').delete());
});
