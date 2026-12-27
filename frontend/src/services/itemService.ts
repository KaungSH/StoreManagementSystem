import api from "./api";
import type { Item, ItemInput } from "../types/item";
type Envelope<T> = { data:T };
const itemService = {
 async list(storeId:string):Promise<Item[]> { return (await api.get<Envelope<Item[]>>(`/items/store/${storeId}`)).data.data; },
 async create(input:ItemInput):Promise<Item> { return (await api.post<Envelope<Item>>("/items",input)).data.data; },
 async update(id:string,input:ItemInput):Promise<Item> { return (await api.put<Envelope<Item>>(`/items/${id}`,input)).data.data; },
 async restock(id:string,amount:number):Promise<Item> { return (await api.post<Envelope<Item>>(`/items/${id}/restock`,null,{params:{amount}})).data.data; },
 async sell(id:string,amount:number):Promise<Item> { return (await api.post<Envelope<Item>>(`/items/${id}/sell`,null,{params:{amount}})).data.data; },
 async remove(id:string):Promise<void> { await api.delete(`/items/${id}`); }
};
export default itemService;
