import {Card} from "../classes/Card";
import {Injectable} from "@angular/core";
import {HttpClient} from "@angular/common/http";


@Injectable({
  providedIn: 'root'
})
export class CardService {
  private backend_url: string;

  constructor(private http: HttpClient) {
    this.backend_url = 'http://localhost:8080/';
  }

  public async getAllCards(): Promise<Card[]> {
    //TODO
    return [];
  }

  public async getCard(id: string): Promise<Card> {
    //TODO
    return new Card();
  }

  public async sendCSV(file: File): Promise<string> {
    //TODO
    return "";
  }

  public async deleteCard(id: string): Promise<string> {
    //TODO
    return "";
  }

  public async editCard(id: string): Promise<string> {
    //TODO
    return "";
  }
}
