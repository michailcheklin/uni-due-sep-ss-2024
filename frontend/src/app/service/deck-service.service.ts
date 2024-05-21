import {Injectable} from '@angular/core';
import {Deck} from '../classes/deck';
import {Observable} from 'rxjs';
import {HttpClient} from '@angular/common/http';

@Injectable({
  providedIn: 'root'
})
export class DeckServiceService {
  backend_url = "http://localhost:8080";

  constructor(private httpClient: HttpClient) {
  }

  public getDeck(id: number): Observable<Deck> {
    return this.httpClient.get<Deck>(this.backend_url+"/decks/finde/"+id);
  }

  public createDeck(name: string, uuid: string) {
    return this.httpClient.post<Deck>(this.backend_url+"/decks/erstellen/"+uuid+"?name="+name, {});
    
  }

  public deleteDeck(deckID: number) {

    return this.httpClient.delete(this.backend_url+"/decks/loescheDeck/"+deckID);
  }

  public addCard(deckID: number, cardID: string) {
    
    return this.httpClient.post(this.backend_url+"/decks/hinzufuegen/"+deckID+"/"+cardID,{});
  }

  public removeCard(deckID: number, cardID: string) {
    
    return this.httpClient.delete(this.backend_url+"/decks/entfernen/"+deckID+"/"+cardID);
  }

  public getFromUser(uuid: string) {
    
    return this.httpClient.get<Deck[]>(this.backend_url+"/decks/UserDecks/"+uuid);
  }


}
