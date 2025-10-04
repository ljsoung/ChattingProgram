package socket;

import java.io.DataInputStream;
import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class Server {
    private static final int PORT = 1702;
    private static Socket socket;
    private static Thread thread;


    public static void main(String[] args) throws IOException {
        System.out.println("서버 실행");
        SessionManager sessionManager = new SessionManager();
        ServerSocket serverSocket = new ServerSocket(PORT);
        Runtime.getRuntime().addShutdownHook(new Thread(() -> {
            System.out.println("\n서버 종료 중... 모든 세션 정리 중입니다.");
            sessionManager.closeAll();
            System.out.println("모든 클라이언트 연결 종료 완료");
        }));
        while(true){
            socket = serverSocket.accept();
            System.out.println("클라이언트와 연결됨");

            Session session = new Session(socket, sessionManager);
            thread = new Thread(session);
            thread.start();
        }
    }
}
