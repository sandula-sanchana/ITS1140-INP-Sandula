package edu.ijse.multi_client_chat_roomsandula;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;

public class ClientHandler implements Runnable {
    Socket socket;

    DataInputStream dataInputStream;

    ClientHandler(Socket socket) {
        this.socket=socket;
        try {
           dataInputStream=new DataInputStream(socket.getInputStream());
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }
    @Override
    public void run() {
         while (true){

             try {
                 String type=dataInputStream.readUTF();
                 if(type.equals("TEXT")){
                     String username=dataInputStream.readUTF();
                     String message=dataInputStream.readUTF();
                     if (message.equals("EXIT")){
                        Server.removeClients(socket);// this removes the client from the socket list
                         Server.messageBroadcaster(type,username,message,socket);
                     }else {
                         Server.messageBroadcaster(type,username,message,socket);
                     }

                 }
             } catch (IOException e) {
                 throw new RuntimeException(e);
             }


         }
    }
}
