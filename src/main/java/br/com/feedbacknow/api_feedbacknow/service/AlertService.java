package br.com.feedbacknow.api_feedbacknow.service;

import br.com.feedbacknow.api_feedbacknow.dto.MessageAlertDTO;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class AlertService {

    // CopyOnWriteArrayList evita erros de concorrência ao remover emitters durante o loop
    private final List<SseEmitter> emitters = new CopyOnWriteArrayList<>();

    public SseEmitter registerEmitter() {
        // Define um timeout (ex: 30 minutos) para evitar que a conexão caia rápido demais
        SseEmitter emitter = new SseEmitter(1800000L);

        emitters.add(emitter);

        emitter.onCompletion(() -> emitters.remove(emitter));
        emitter.onTimeout(() -> emitters.remove(emitter));
        emitter.onError((e) -> emitters.remove(emitter));

        return emitter;
    }

    public void sendToAll(MessageAlertDTO alert) {
        for (SseEmitter emitter : emitters) {
            try {
                // ✅ O segredo está aqui: usar .data() para enviar o DTO como JSON
                // O React escuta por padrão eventos do tipo "message"
                emitter.send(SseEmitter.event()
                        .name("message") // Nome que o eventSource.onmessage escuta
                        .data(alert));   // O Spring converterá o DTO para JSON automaticamente
            } catch (IOException e) {
                // Se o cliente desconectou, removemos o emitter da lista
                emitters.remove(emitter);
            }
        }
    }
}
