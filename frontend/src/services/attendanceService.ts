import api from "./api";
import type { AttendanceInput, AttendanceRecord } from "../types/attendance";
const attendanceService = {
 async list():Promise<AttendanceRecord[]>{return (await api.get<AttendanceRecord[]>("/attendance-records")).data;},
 async checkIn(storeId:string):Promise<AttendanceRecord>{return (await api.post<AttendanceRecord>(`/attendance-records/check-in/${storeId}`)).data;},
 async checkOut():Promise<AttendanceRecord>{return (await api.post<AttendanceRecord>("/attendance-records/check-out")).data;},
 async update(id:string,data:AttendanceInput):Promise<AttendanceRecord>{return (await api.put<AttendanceRecord>(`/attendance-records/${id}`,data)).data;},
 async remove(id:string):Promise<void>{await api.delete(`/attendance-records/${id}`);}
};
export default attendanceService;
