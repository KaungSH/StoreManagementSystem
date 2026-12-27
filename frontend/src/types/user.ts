export type StaffRole = "STAFF" | "MANAGER";

export interface PendingUser {
  userId: string;
  fullname: string;
  email: string;
  profileImgPath: string | null;
  salary: number | null;
  role: "STAFF" | "MANAGER" | "OWNER";
  isActive: boolean;
  isFired?: boolean;
  activatedBy: string | null;
}

export interface ActivationRequest {
  salary: number;
  role?: StaffRole;
}

export interface UserProfile {
    userId: string;
    fullname: string;
    email: string;
    profileImgPath: string | null;
}

export interface SalaryRecord {
  salaryRecordId: string;
  amount: number;
  issuedAt: string;
  recordedAt: string;
  updatedAt: string | null;
  issuedBy: string;
  issuedTo: string;
}
