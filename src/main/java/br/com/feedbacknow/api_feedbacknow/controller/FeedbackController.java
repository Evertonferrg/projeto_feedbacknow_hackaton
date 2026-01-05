package br.com.feedbacknow.api_feedbacknow.controller;

import br.com.feedbacknow.api_feedbacknow.domain.SentimentEntity;
import br.com.feedbacknow.api_feedbacknow.dto.PaginaResponse;
import br.com.feedbacknow.api_feedbacknow.dto.SentimentoResponse;
import br.com.feedbacknow.api_feedbacknow.dto.StatsResponse;
import br.com.feedbacknow.api_feedbacknow.service.SentimentService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class FeedbackController {

    private final SentimentService sentimentService;

    public FeedbackController(SentimentService sentimentService) {
        this.sentimentService = sentimentService;
    }

    // Rota para dashboard (feedbacks com paginação)
    @GetMapping("/feedbacks")
    public ResponseEntity<PaginaResponse<SentimentoResponse>> getFeedbacks(
            @PageableDefault(size = 10, sort = "criadoEm", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<SentimentoResponse> page = sentimentService.listarTodos(pageable);

        PaginaResponse<SentimentoResponse> response = new PaginaResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getTotalElements(),
                page.getTotalPages()
        );

        return ResponseEntity.ok(response);
    }

    // Rota para estatísticas (dashboard)
    @GetMapping("/feedbacks/stats")
    public ResponseEntity<StatsResponse> getStats() {
        return ResponseEntity.ok(sentimentService.obterEstatisticas(null));
    }

    // Rota para todos os comentários (igual a /sentiments)
    @GetMapping("/sentimentos")
    public ResponseEntity<PaginaResponse<SentimentoResponse>> getAllSentimentos(
            @PageableDefault(size = 20, sort = "criadoEm", direction = Sort.Direction.DESC) Pageable pageable) {

        Page<SentimentoResponse> page = sentimentService.listarTodos(pageable);

        PaginaResponse<SentimentoResponse> response = new PaginaResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getTotalElements(),
                page.getTotalPages()
        );

        return ResponseEntity.ok(response);
    }
}

