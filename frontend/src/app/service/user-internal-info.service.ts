import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable, of } from 'rxjs';
import { ObjUserInternalInfo } from '../classes/userInternalInfo';
import { Karte } from '../classes/karte';
    
interface requestBody {
    userId: string;
    rarity: string;
  } 


  @Injectable({
  providedIn: 'root'
})  


export class UserInternalInfoService {

  private baseUrl = 'http://localhost:8080/lootboxen';

  constructor(
    private http: HttpClient,
  ) { }

  getUserInternalInfo(userId: string): Observable<ObjUserInternalInfo> {
    return this.http.get<ObjUserInternalInfo>(`${this.baseUrl}/${userId}`);
  }

  buyBox(userId: string, rarity: string): Observable<boolean> {

    const BuyBoxRequest: requestBody = { userId, rarity };
    return this.http.post<boolean>(`${this.baseUrl}/buy`, BuyBoxRequest);
    }

  updateBoxCount(userId: string, boxes: { bronze: number, silver: number, gold: number }): Observable<void> {
    return this.http.put<void>(`${this.baseUrl}/update`, { userId, boxes });
  }

  receiveCards(userId: string, rarity: string): Observable<Karte[]> {
    const params = { userId, rarity };
    return this.http.get<Karte[]>(`${this.baseUrl}/receiveCards`, { params });
  }


  
  
  // getUserInternalInfo(userId: string): Observable<ObjUserInternalInfo> {
  //   const dummyUserInternalInfo: ObjUserInternalInfo = {
  //     userId: Number(userId),
  //     bronzeBoxes: 5,
  //     silverBoxes: 3,
  //     goldBoxes: 1,
  //     collectedCards: ['Card1', 'Card2', 'Card3']
  //   };
  //   return of(dummyUserInternalInfo);
  // }

  // // Simulated response for buyBox
  // buyBox(userId: string, rarity: 'bronze' | 'silver' | 'gold'): Observable<boolean> {
  //   // Assume the user always has enough coins for simplicity
  //   return of(true);
  // }

  // // Simulated response for updateBoxCount
  // updateBoxCount(userId: string, boxes: { bronze: number, silver: number, gold: number }): Observable<void> {
  //   // Simply return an observable of void
  //   return of(void 0);
  // }
}
