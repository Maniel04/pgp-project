export type KeySize = 1024 | 2048 | 3072;

export interface KeyGenerationRequest {
  name: string;
  email: string;
  keySize: KeySize;
}

export interface PublicKeyInfo {
  keyId: string;
  fingerprint: string;
  userId: string;
  keySize: number;
  createdAt: string;
  n: string;
  e: string;
}

export interface KeyGenerationStep {
  n: number;
  title: string;
  explanation: string;
  value: string;
  secret: boolean;
}

export interface KeyGenerationResult {
  key: PublicKeyInfo;
  steps: KeyGenerationStep[];
}
