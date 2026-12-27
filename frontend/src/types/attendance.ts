export interface AttendanceRecord { attendanceRecordId:string; recordedAt:string; updatedAt:string|null; arrivedAt:string; leavedAt:string|null; date:string; userId:string; employeeName:string; storeId:string; storeName:string; status:"OPENED"|"CLOSED"; }
export interface AttendanceInput { employeeId:string; storeId:string; date:string; arrivedAt:string; leavedAt:string|null; }
