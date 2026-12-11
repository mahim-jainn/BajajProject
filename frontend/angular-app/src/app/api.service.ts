import { Injectable, inject } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { environment } from '../environments/environment';
import { Balance, Movement, Product } from './models';
@Injectable({providedIn:'root'}) export class ApiService {
 private http=inject(HttpClient);
 products(search=''):Observable<Product[]>{const params=search?new HttpParams().set('search',search):undefined;return this.http.get<Product[]>(`${environment.catalogApi}/products`,{params});}
 saveProduct(data:Partial<Product>,id?:number):Observable<Product>{return id?this.http.put<Product>(`${environment.catalogApi}/products/${id}`,data):this.http.post<Product>(`${environment.catalogApi}/products`,data);}
 deleteProduct(id:number):Observable<void>{return this.http.delete<void>(`${environment.catalogApi}/products/${id}`);}
 balances():Observable<Balance[]>{return this.http.get<Balance[]>(`${environment.inventoryApi}/inventory`);}
 movements(productId:number):Observable<Movement[]>{return this.http.get<Movement[]>(`${environment.inventoryApi}/inventory/${productId}/movements`);}
 move(productId:number,body:{type:string;quantity:number;reference:string;note:string}):Observable<Movement>{return this.http.post<Movement>(`${environment.inventoryApi}/inventory/${productId}/movements`,body);}
}
