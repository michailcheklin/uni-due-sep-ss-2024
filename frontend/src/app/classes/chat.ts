

export class ChatRoom {

    participantList: number[];
    chatRoomId: string;
    chatName: string;
    
    constructor(chatRoomId: string, chatName: string, paricipantList: number[]){
        this.participantList=paricipantList;
        this.chatName=chatName;
        this.chatRoomId=chatRoomId;
    }
}
