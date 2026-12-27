import api from "./api";
import type { MonthlyReport, MonthlyReportInput, Store, StoreInput } from "../types/store";
const storeService = {
  async getStores(): Promise<Store[]> { return (await api.get<Store[]>("/stores")).data; },
  async createStore(data: StoreInput): Promise<Store> { return (await api.post<Store>("/stores", data)).data; },
  async updateStore(id: string, data: StoreInput): Promise<Store> { return (await api.put<Store>(`/stores/${id}`, data)).data; },
  async deleteStore(id: string): Promise<void> { await api.delete(`/stores/${id}`); },
  async getReports(storeId?: string): Promise<MonthlyReport[]> { return (await api.get<MonthlyReport[]>("/monthly-reports", { params: storeId ? { storeId } : {} })).data; },
  async createReport(storeId: string, data: MonthlyReportInput): Promise<MonthlyReport> { return (await api.post<MonthlyReport>(`/monthly-reports/stores/${storeId}`, data)).data; },
  async updateReport(id: string, data: MonthlyReportInput): Promise<MonthlyReport> { return (await api.put<MonthlyReport>(`/monthly-reports/${id}`, data)).data; },
  async deleteReport(id: string): Promise<void> { await api.delete(`/monthly-reports/${id}`); },
};
export default storeService;
