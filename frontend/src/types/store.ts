export interface Store { storeId: string; name: string; location: string; budget: number; managerId: string | null; }
export interface StoreInput { name: string; location: string; budget: number; managerId: string | null; }
export type ReportMonth = "JAN"|"FEB"|"MAR"|"APR"|"MAY"|"JUN"|"JUL"|"AUG"|"SEP"|"OCT"|"NOV"|"DEC";
export interface MonthlyReport { monthlyReportId: string; finalBudget: number; monthExpenses: number; monthIncomes: number; monthNetIncomes: number; month: ReportMonth; year: number; reportedAt: string; updatedAt: string | null; reportedBy: string; storeId: string; storeName: string; }
export interface MonthlyReportInput { finalBudget: number; monthExpenses: number; monthIncomes: number; monthNetIncomes: number; month: ReportMonth; year: number; }
