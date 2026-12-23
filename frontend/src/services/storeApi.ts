import axios from 'axios';
import type {
  ApiResponse,
  CreateStoreRequest,
  EmployeeUser,
  ItemRequestModel,
  ItemResponseModel,
  StoreResponse,
} from '../types/store';

export const apiClient = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL ?? 'http://localhost:8080',
  headers: { 'Content-Type': 'application/json' },
});

export function setAuthToken(token: string | null) {
  if (token) {
    apiClient.defaults.headers.common.Authorization = `Bearer ${token}`;
  } else {
    delete apiClient.defaults.headers.common.Authorization;
  }
}

async function unwrap<T>(request: Promise<{ data: ApiResponse<T> }>): Promise<T> {
  const { data: payload } = await request;
  if (!payload.success) {
    throw new Error(payload.message || 'Request failed');
  }
  return payload.data;
}

async function unwrapRaw<T>(request: Promise<{ data: T }>): Promise<T> {
  const { data } = await request;
  return data;
}

export const storeApi = {
  listStores: () =>
    unwrapRaw(apiClient.get<StoreResponse[]>('/api/owner/stores')),

  createStore: (payload: CreateStoreRequest) =>
    unwrapRaw(apiClient.post<StoreResponse>('/api/owner/stores', payload)),

  getStoreItems: (storeId: string) =>
    unwrapRaw(apiClient.get<ItemResponseModel[]>(`/api/items/store/${storeId}`)),

  createItem: (item: ItemRequestModel) =>
    unwrapRaw(apiClient.post<ItemResponseModel>('/api/items', item)),

  restockItem: (itemId: string, amount: number) =>
    unwrapRaw(
      apiClient.post<ItemResponseModel>(
        `/api/items/${itemId}/restock`,
        null,
        { params: { amount } },
      ),
    ),

  sellItem: (itemId: string, amount: number) =>
    unwrapRaw(
      apiClient.post<ItemResponseModel>(
        `/api/items/${itemId}/sell`,
        null,
        { params: { amount } },
      ),
    ),

  listEmployees: () =>
    unwrapRaw(apiClient.get<EmployeeUser[]>('/api/manager/employees')),

  hireEmployee: (employee: EmployeeUser) =>
    unwrapRaw(apiClient.post<EmployeeUser>('/api/manager/employees', employee)),

  fireEmployee: (userId: string) =>
    unwrapRaw(apiClient.delete<void>(`/api/manager/employees/${userId}`)),
};
