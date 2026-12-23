import { apiClient, setAuthToken } from './storeApi';
import type {
  ApiResponse,
  AuthSession,
  LoginRequest,
  RegisterRequest,
  Role,
} from '../types/store';

function decodeRoleFromJwt(token: string): Role {
  try {
    const payloadPart = token.split('.')[1];
    if (!payloadPart) return 'STAFF';
    const json = JSON.parse(atob(payloadPart.replace(/-/g, '+').replace(/_/g, '/')));
    const rawRole = String(json.role ?? json.authorities?.[0] ?? 'STAFF').replace(/^ROLE_/, '');
    if (rawRole === 'OWNER' || rawRole === 'MANAGER' || rawRole === 'STAFF') {
      return rawRole;
    }
    return 'STAFF';
  } catch {
    return 'STAFF';
  }
}

export const authApi = {
  async login(credentials: LoginRequest): Promise<AuthSession> {
    // Adjust path/shape if your AuthController uses a different response field name
    const { data } = await apiClient.post<
      ApiResponse<{ token?: string; accessToken?: string; role?: Role; fullname?: string }> | string
    >('/api/auth/generateToken', credentials);

    const token =
      typeof data === 'string'
        ? data
        : data.data?.token ?? data.data?.accessToken ?? '';

    if (!token) {
      throw new Error('Login succeeded, but no JWT token was returned');
    }

    const role =
      typeof data === 'object' && data.data?.role
        ? data.data.role
        : decodeRoleFromJwt(token);

    const fullname = typeof data === 'object' ? data.data?.fullname : undefined;
    setAuthToken(token);

    return { token, role, email: credentials.email, fullname };
  },

  async register(payload: RegisterRequest): Promise<void> {
    await apiClient.post('/api/auth/register', payload);
  },
};
