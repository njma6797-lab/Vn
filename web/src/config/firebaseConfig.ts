export interface FirebaseClientConfig {
  apiKey: string;
  authDomain: string;
  projectId: string;
  storageBucket: string;
  messagingSenderId: string;
  appId: string;
}

// Public Firebase client configuration matching Android app com.aistudio.vndigital.kxmpzq.
// Can be overridden via Vite environment variables (VITE_FIREBASE_*).
export const FIREBASE_CONFIG: FirebaseClientConfig = {
  apiKey: import.meta.env.VITE_FIREBASE_API_KEY || 'AIzaSyB1JJrkvnZ4GgsQUq5l__h16jg6EjjA_nU',
  authDomain: import.meta.env.VITE_FIREBASE_AUTH_DOMAIN || 'gen-lang-client-0743326320.firebaseapp.com',
  projectId: import.meta.env.VITE_FIREBASE_PROJECT_ID || 'gen-lang-client-0743326320',
  storageBucket: import.meta.env.VITE_FIREBASE_STORAGE_BUCKET || 'gen-lang-client-0743326320.firebasestorage.app',
  messagingSenderId: import.meta.env.VITE_FIREBASE_MESSAGING_SENDER_ID || '780734535134',
  appId: import.meta.env.VITE_FIREBASE_APP_ID || '1:780734535134:android:b40c38bc9fc33b291bf94f',
};

export const FIRESTORE_DATABASE_ID: string =
  import.meta.env.VITE_FIRESTORE_DATABASE_ID ||
  'ai-studio-android-vndigita-92ddb5a2-ce5f-4538-a570-79721f00881d';

export interface FirebaseConfigCheck {
  ok: boolean;
  missing: string[];
}

export function validateFirebaseConfig(): FirebaseConfigCheck {
  const missing: string[] = [];
  if (!FIREBASE_CONFIG.apiKey) missing.push('VITE_FIREBASE_API_KEY');
  if (!FIREBASE_CONFIG.authDomain) missing.push('VITE_FIREBASE_AUTH_DOMAIN');
  if (!FIREBASE_CONFIG.projectId) missing.push('VITE_FIREBASE_PROJECT_ID');
  if (!FIREBASE_CONFIG.appId) missing.push('VITE_FIREBASE_APP_ID');
  if (!FIRESTORE_DATABASE_ID) missing.push('VITE_FIRESTORE_DATABASE_ID');
  return { ok: missing.length === 0, missing };
}
