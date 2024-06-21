import {Injectable} from '@angular/core';
import {User} from "../classes/user";
import {HttpClient} from "@angular/common/http";
import {Observable} from "rxjs";

@Injectable({
  providedIn: 'root'
})
export class FriendServiceService {
  private backend_url: string;

  constructor(private httpClient: HttpClient) {
    this.backend_url = "http://localhost:8080";
  }

  public getAllFriends(idOfUser: string, senderID: string): Observable<User[]> {
    return this.httpClient.get<User[]>(this.backend_url + "/friendsList/getList/" + idOfUser + "?senderId=" + senderID);
    // return new Observable<User[]>((subscriber) => {
    //     subscriber.next([new User("0", "Gustaf"), new User("1", "Franziskus"), new User("2","Josef")]);
    //     subscriber.complete();
    //   }
    // );
  }

  public getAllRequests(uuid: string) {
    return this.httpClient.get<string[]>(this.backend_url + "/friendsList/getRequests/" + uuid);
    //   return new Observable<User[]>((subscriber) => {
    //     subscriber.next([new User("0", "Gustaf"), new User("1", "Franziskus")]);
    //     subscriber.complete();
    //   }
    // );
  }

  public addFriend(uuid: string, email: string) {
    return this.httpClient.post(this.backend_url + "/friendRequest/sendFriendRequest?requestedEmail=" + email + "&senderId=" + uuid, {}, {responseType: "text"});
  }

  public acceptFriendRequest(receiver_id: string, sender_id: string) {
    console.log(receiver_id, sender_id)
    return this.httpClient.post(this.backend_url + "/friendsList/" + receiver_id + "/accepted/" + sender_id, {}, {responseType: "text"});
  }

  public denyFriendRequest(uuid: string, receiver_id: string) {
    return this.httpClient.post(this.backend_url + "/declineRequest?receiverId=" + receiver_id + "&userId=" + uuid, {}, {responseType: "text"});
  }

  public removeFriend(uuid: string, friendid: string) {
    return this.httpClient.delete(this.backend_url + "/friendsList/" + uuid + "/remove/" + friendid, {responseType: "text"});
  }

  public changePrivacy(uuid: string, privacy: boolean) {
    return this.httpClient.put(this.backend_url + "/friendsList/" + uuid + "/privacy", {"isPrivate": privacy}, {responseType: "text"});
  }


  public initiateDuel(uuid: string, id: string): Observable<any> {
    //TODO
    console.log(`Initiate duel ${id}`);
    return this.httpClient.get(this.backend_url);
  }
}
