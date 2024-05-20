import {Injectable} from '@angular/core';
import {HttpClient} from "@angular/common/http";
import {Observable} from "rxjs";
import {User} from "../classes/user";

@Injectable({
  providedIn: 'root'
})
export class UserService {
  private backend_url: string;

  constructor(private httpClient: HttpClient) {
    this.backend_url = "http://localhost:8080";
  }

  public getUserData(id: string): Observable<User> {
    if (id == "666") {
      return new Observable<User>(subscriber => subscriber.next(new User("666", "Franz")))
    }
<<<<<<< HEAD
    return this.httpClient.get<User>(this.backend_url + "/benutzer/suchen/" + id);
=======
    return this.httpClient.get<User>(this.backend_url + "/user/" + id);
>>>>>>> origin/main
  }

  public sendProfilePicture(file: File) {
    //let formData = new FormData();
    //formData.append("file", file);
    return this.httpClient.post<File>(this.backend_url, file)
  }
}
