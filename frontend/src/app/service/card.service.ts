import {Injectable} from '@angular/core';
import {HttpClient} from "@angular/common/http";
import {Karte} from "../classes/karte";

@Injectable({
  providedIn: 'root'
})
export class CardService {
  private backend_url: string;

  constructor(private httpClient: HttpClient) {
    this.backend_url = "http://localhost:8080";
  }

  public getAllCards() {
    return this.httpClient.get<Karte[]>(this.backend_url + "/karte/get-all-cards/");
  }

  public getCard(id: string) {
    return this.httpClient.get<Karte>(this.backend_url + "/karte/get/" + id);
  }

  public sendCSV(file: File) {
    let form = new FormData();
    form.append("file", file);
    return this.httpClient.post<File>(this.backend_url + "/karte/send-csv", form);
  }

  public sendCard(karte: Karte) {
    return this.httpClient.post(this.backend_url + "/karte/create/", karte, {responseType: 'text'});
  }

  public deleteCard(id: number) {
    return this.httpClient.delete(this.backend_url + "/karte/delete/?karteID=" + id, {responseType: "text"})
  }

  public editCard(id: string) {
    //TODO
    return "";
  }
}
