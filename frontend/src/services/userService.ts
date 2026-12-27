import api from "./api";
import type { PendingUser, ActivationRequest, UserProfile, StaffRole, SalaryRecord } from "../types/user";

export const userService = {
  async getPendingUsers(): Promise<PendingUser[]> {
    const response = await api.get<PendingUser[]>("/auth/pending");
    return response.data;
  },

  async activateUser(
    userId: string,
    data: ActivationRequest
  ): Promise<void> {
    await api.patch(`/auth/${userId}/activate`, data);
  },

  async getEmployees(): Promise<PendingUser[]> {
    const response = await api.get<PendingUser[]>("/users/list");
    return response.data;
  },

  async updateEmployeeRole(userId: string, role: StaffRole): Promise<void> {
    await api.put(`/users/${userId}/role`, { role });
  },

  async updateEmployeePay(userId: string, salary: number): Promise<void> {
    await api.put(`/users/${userId}/pay`, { salary });
  },

  async fireEmployee(userId: string): Promise<void> {
    await api.put(`/users/${userId}/fire`);
  },

  async getFiredEmployees(): Promise<PendingUser[]> {
    const response = await api.get<PendingUser[]>("/users/fired");
    return response.data;
  },

  async getSalaryRecords(): Promise<SalaryRecord[]> {
    const response = await api.get<SalaryRecord[]>("/salary-records");
    return response.data;
  },

  async updateSalaryRecord(recordId: string, amount: number): Promise<SalaryRecord> {
    const response = await api.put<SalaryRecord>(`/salary-records/${recordId}`, { amount });
    return response.data;
  },

  async deleteSalaryRecord(recordId: string): Promise<void> {
    await api.delete(`/salary-records/${recordId}`);
  },

  async rehireEmployee(userId: string): Promise<void> {
    await api.put(`/users/${userId}/rehire`);
  },

  async createSalaryRecord(issuedTo: string, amount: number): Promise<SalaryRecord> {
    const response = await api.post<SalaryRecord>("/salary-records", { issuedTo, amount });
    return response.data;
  },

  async getMyProfile(): Promise<UserProfile> {
    const response = await api.get<UserProfile>("/users/me");
    return response.data;
  },

  async updateMyProfile(formData: FormData): Promise<UserProfile> {
    const response = await api.put<UserProfile>("/users/me", formData);
    return response.data;
  },
};

export default userService;