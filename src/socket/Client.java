package socket;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.Scanner;

public class Client {
    private static final int PORT = 1702;
    private static Socket socket;

    public static void main(String[] args) throws IOException {
        System.out.println("클라이언트 실행");
        socket = new Socket("localhost", PORT);
        System.out.println("서버와 연결됨");
        Thread writeThread = new Thread(new WriteHandler());
        writeThread.start();
        Thread readThread = new Thread(new ReadHandler());
        readThread.start();
    }

    static class ReadHandler implements Runnable{

        @Override
        public void run() {
            try(DataInputStream input = new DataInputStream(socket.getInputStream())){
                while(true){

                    String message = input.readUTF();
                    System.out.println(message);
                }
            } catch (IOException e){
                System.out.println("클라이언트가 종료되었습니다.");
            }

        }
    }

    static class WriteHandler implements Runnable{
        private static final String DELIMITER = "|";

        @Override
        public void run() {
            try(DataOutputStream output = new DataOutputStream(socket.getOutputStream());
                Scanner scanner = new Scanner(System.in)){
                System.out.print("이름을 입력해주세요 : ");
                String userName = scanner.nextLine();
                output.writeUTF("/join" + DELIMITER + userName);
                while(true){
                    String message = scanner.nextLine();

                    if (message.equals("/exit")){
                        System.out.println("접속을 종료합니다.");
                        try {
                            socket.close(); // 소켓 닫기 → ReadHandler도 IOException 발생하며 종료됨
                        } catch (IOException e) {
                            // 이미 닫혔을 수 있으니 무시
                        }
                        break; // WriteHandler 루프 종료
                    }

                    output.writeUTF(message);
                }
            } catch (IOException e){
                System.out.println("클라이언트가 종료되었습니다.");
            }
        }
    }
}
