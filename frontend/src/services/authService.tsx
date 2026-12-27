import api from "./api";
import type { AuthRequest, AuthUser } from "../types/auth";

const authService = {

  async login(credentials: AuthRequest): Promise<void> {
    await api.post("/auth/login", credentials);
  },

  async getCurrentUser(): Promise<AuthUser> {
    const response = await api.get<AuthUser>("/auth/me");
    return response.data;
  },

  async logout(): Promise<void> {
    await api.post("/auth/logout");
  },

};

export default authService;