export class Messages {

    messageId: String="";
    message: String="";
    chatRoomId: String="";
    senderId: String="";
    read: boolean=false;

    constructor( messageId: String,message: String, chatRoomId: String, senderId: String,read: boolean ){
        this.messageId=messageId;
        this.message=message;
        this.chatRoomId=chatRoomId;
        this.senderId=senderId;
        this.read=read;
    }
}
