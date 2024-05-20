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

  public getAllFriends(requester_id: string, profile_id: string): Observable<User[]> {
<<<<<<< HEAD
    return this.httpClient.get<User[]>(this.backend_url + "/friendsList/getList/" + profile_id + "?request_by=" + requester_id);
=======
    return this.httpClient.get<User[]>(this.backend_url+"/friendsList/getList/" + profile_id + "?request_by=" + requester_id);
>>>>>>> origin/main
    // return new Observable<User[]>((subscriber) => {
    //     subscriber.next([new User("0", "Gustaf"), new User("1", "Franziskus")]);
    //     subscriber.complete();
    //   }
    // );
  }

  public getAllRequests(uuid: string) {
    return this.httpClient.get<User[]>(this.backend_url + "/friends/requests/" + uuid);
  }

  public addFriend(uuid: string, email: string) {
<<<<<<< HEAD
    return this.httpClient.post(this.backend_url + "/friendRequest/sendFriendRequest?requestedEmail=" + email + "&senderId=" + uuid, {});
  }

  public acceptFriendRequest(receiver_id: string, sender_id: string) {
    return this.httpClient.post(this.backend_url + "/friendsList/" + receiver_id + "/accepted/" + sender_id, {})
=======
    return this.httpClient.post(this.backend_url + "/friendRequest/sendFriendRequest?requestedEmail=" +email + "&senderID=" + uuid , {});
  }

  public acceptFriendRequest(receiver_id: string, sender_id: string) {
    return this.httpClient.post(this.backend_url + "/friendsList/" + receiver_id + "/accepted/" + sender_id,{})
>>>>>>> origin/main
  }

  public denyFriendRequest(uuid: string, id: string) {
    return this.httpClient.post(this.backend_url + "/friends/deny", {"uuid": uuid, "friendId": id})
  }

  public removeFriend(uuid: string, id: string) {
<<<<<<< HEAD
    return this.httpClient.post(this.backend_url + "/friendsList/" + uuid + "/remove/" + id, {})
=======
    return this.httpClient.post(this.backend_url + "/friendsList/"+ uuid +"/remove/" + id, {})
>>>>>>> origin/main
  }

  public initiateDuel(uuid: string, id: string): Observable<any> {
    //TODO
    console.log(`Initiate duel ${id}`);
    return this.httpClient.get(this.backend_url);
  }
}
