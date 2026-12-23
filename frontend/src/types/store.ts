export type Role = 'STAFF' | 'MANAGER' | 'OWNER';

export interface LoginRequest {
  email: string;
  password: string;
}

export interface RegisterRequest {
  fullname: string;
  email: string;
  password: string;
  salary?: number;
}

export interface AuthSession {
  token: string;
  role: Role;
  email: string;
  fullname?: string;
}

export interface ApiResponse<T> {
  success: boolean;
  statusCode: number;
  message: string;
  dateTime?: string;
  data: T;
  error?: string | null;
}

export interface ItemResponseModel {
  itemId: string;
  name: string;
  price: number;
  quantity: number;
  active: boolean;
  storeId: string;
  createdAt: string;
}

export interface ItemRequestModel {
  name: string;
  price: number;
  quantity: number;
  storeId: string;
}

export interface EmployeeUser {
  userId: string;
  fullname: string;
  email: string;
  password?: string | null;
  profileImgPath?: string | null;
  salary: number;
  role?: Role;
}
export interface CreateStoreRequest {
  name: string;
  address?: string;
}

export interface StoreResponse {
  storeId: string;
  name: string;
  address?: string;
  ownerEmail?: string;
}
export interface CreateStoreRequest {
  name: string;
  location: string;
  budget?: number;
  managerId: string;
}

export interface StoreResponse {
  storeId: string;
  name: string;
  location: string;
  budget: number;
  managerId: string;
}
