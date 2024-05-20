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

  public getDeck(id: string): Observable<Deck> {
    return this.httpClient.get<Deck>(this.backend_url+"/decks/finde/"+id);
  }

  public createDeck(name: string, uuid: string) {

    return this.httpClient.post<Deck>(this.backend_url+"/decks/erstellen/"+uuid, name);
  }

  public deleteDeck(deckID: string) {

    return this.httpClient.delete(this.backend_url+"/decks/loescheDeck/"+deckID);
  }

  public addCard(deckID: string, cardID: string) {
    
    return this.httpClient.post(this.backend_url+"/decks/hinzufuegen/"+deckID+"/"+cardID,{});
  }

  public removeCard(deckID: string, cardID: string| undefined) {
    
    return this.httpClient.delete(this.backend_url+"/decks/entfernen/"+deckID+"/"+cardID);
  }

  public getFromUser(uuid: string | undefined) {
    
    return this.httpClient.get<string[]>(this.backend_url+"/decks/UserDecks/"+uuid);
  }


}
