package socket;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class SessionManager {
    List<Session> sessions = new ArrayList<>();

    public void add(Session session){
        sessions.add(session);
    }

    public void remove(Session session){
        sessions.remove(session);
    }

    public void printUsersAll(Session requester) {
        StringBuilder sb = new StringBuilder();
        sb.append("현재 접속 중인 사용자 목록:\n");

        if (sessions.isEmpty()) {
            sb.append("(현재 접속 중인 사용자가 없습니다.)");
        } else {
            for (Session session : sessions) {
                String name = session.getUserName();
                // 요청자 본인은 표시를 따로 해주면 보기 좋음
                if (session == requester) {
                    sb.append("- ").append(name).append(" (나)\n");
                } else {
                    sb.append("- ").append(name).append("\n");
                }
            }
        }

        try {
            requester.getOutput().writeUTF(sb.toString());
        } catch (IOException e) {
            System.out.println("사용자 목록 전송 중 오류 발생: " + e.getMessage());
        }
    }


    public void closeAll(){
        for (Session session : sessions) {
            session.close();
        }
        sessions.clear();
    }

    public void sendMessage(Session sender, String message) {
        for (Session session : sessions) {
            try {
                session.getOutput().writeUTF(">> " + sender.getUserName() + " : " + message);
            } catch (IOException e) {
                System.out.println("메시지 전송 중 오류 발생: " + e.getMessage());
            }
        }
    }

}

