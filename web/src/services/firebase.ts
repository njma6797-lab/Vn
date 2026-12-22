import { initializeApp, getApps, type FirebaseApp } from 'firebase/app';
import {
  getAuth,
  GoogleAuthProvider,
  signInWithPopup,
  signInWithRedirect,
  signOut,
  type Auth,
} from 'firebase/auth';
import { getFirestore, type Firestore } from 'firebase/firestore';
import { FIREBASE_CONFIG, FIRESTORE_DATABASE_ID, validateFirebaseConfig } from '../config/firebaseConfig';

export interface FirebaseHandle {
  app: FirebaseApp;
  auth: Auth;
  db: Firestore;
  provider: GoogleAuthProvider;
}

export interface FirebaseInitResult {
  ready: boolean;
  handle: FirebaseHandle | null;
  error: string | null;
  missingKeys: string[];
}

let cachedResult: FirebaseInitResult | null = null;

export function getFirebase(): FirebaseInitResult {
  if (cachedResult) return cachedResult;

  const check = validateFirebaseConfig();
  if (!check.ok) {
    cachedResult = {
      ready: false,
      handle: null,
      error: `Missing required Firebase config: ${check.missing.join(', ')}`,
      missingKeys: check.missing,
    };
    return cachedResult;
  }

  try {
    const existingApp = getApps()[0];
    const app = existingApp ?? initializeApp(FIREBASE_CONFIG);
    const auth = getAuth(app);
    const db = getFirestore(app, FIRESTORE_DATABASE_ID);
    const provider = new GoogleAuthProvider();
    provider.setCustomParameters({ prompt: 'select_account' });

    cachedResult = {
      ready: true,
      handle: { app, auth, db, provider },
      error: null,
      missingKeys: [],
    };
    return cachedResult;
  } catch (err) {
    const message = err instanceof Error ? err.message : 'Unable to initialize Firebase SDK';
    cachedResult = {
      ready: false,
      handle: null,
      error: message,
      missingKeys: [],
    };
    return cachedResult;
  }
}

export async function signInWithGoogle(handle: FirebaseHandle): Promise<void> {
  try {
    await signInWithPopup(handle.auth, handle.provider);
  } catch (err: unknown) {
    const code = (err as { code?: string })?.code ?? '';
    if (code === 'auth/popup-blocked' || code === 'auth/cancelled-popup-request') {
      await signInWithRedirect(handle.auth, handle.provider);
      return;
    }
    throw err;
  }
}

export async function signOutUser(handle: FirebaseHandle): Promise<void> {
  await signOut(handle.auth);
}
