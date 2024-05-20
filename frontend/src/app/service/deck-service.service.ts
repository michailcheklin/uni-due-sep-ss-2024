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

<<<<<<< HEAD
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
    
=======
  public getDeck(id: string, uuid: string): Observable<Deck> {
    //TODO
    return this.httpClient.get<Deck>(this.backend_url+"/decks/"+id+"/"+uuid);
  }

  public createDeck(name: string, uuid: string) {
    //TODO
    return this.httpClient.post(this.backend_url+"/decks/erstellen/"+uuid, {name});
  }

  public deleteDeck(deckID: string) {
    return this.httpClient.post(this.backend_url+"/decks/", {deckID})
  }

  public async addCard(deckID: string, cardID: string| undefined) {
    //TODO
    return this.httpClient.post(this.backend_url+"/decks/hinzufügen/"+deckID+"/"+cardID,{});
  }

  public async removeCard(deckID: string, cardID: string| undefined) {
    //TODO
    return this.httpClient.get(this.backend_url+"/decks/entfernen"+cardID);
  }

  public getFromUser(uuid: string | undefined) {
>>>>>>> origin/main
    return this.httpClient.get<string[]>(this.backend_url+"/decks/UserDecks/"+uuid);
  }


}
