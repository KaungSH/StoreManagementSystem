export interface AuthRequest {
  email: string;
  password: string;
}

export type Role = "STAFF" | "MANAGER" | "OWNER" | "PENDING" | "FIRED";

export interface AuthUser {
  userId: string;
  email: string;
  role: Role;
  isActive: boolean;
  isFired?: boolean;
  fullname?: string;
  profileImgPath?: string | null;
}