export type ProofKind = 'IDENTITY' | 'ENROLMENT' | 'WORK';

export interface Proof {
  proof_id: number;
  kind: ProofKind;
  file_type?: string;
  file_size?: number;
  created_at: string;
}
