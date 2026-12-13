package com.sasx.sascoa_jax.controller;

import com.sasx.sascoa_jax.model.VeiculoOS;
import com.sasx.sascoa_jax.repository.VeiculoRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.*;

@RestController
@RequestMapping("/admin")
@CrossOrigin(origins = "*") // Libera acesso para o Liver Server e Netlify
@Tag(name = "Painel Administrativo (Tela 3)", description = "Microsserviços Java SASCOA-JAX")
public class AdminTela3Controller {

    private final VeiculoRepository repository;

    @Value("${admin.pin:1234}")
    private String adminPinConfig;

    public AdminTela3Controller(VeiculoRepository repository) {
        this.repository = repository;
    }

    private boolean isPinValido(String pin) {
        return pin != null && pin.equals(adminPinConfig);
    }

    @PostMapping("/login")
    @Operation(summary = "Validar PIN administrativo")
    public ResponseEntity<?> login(@RequestBody Map<String, String> body) {
        String pin = body.get("pin");
        if (isPinValido(pin)) {
            return ResponseEntity.ok(Map.of("status", "autorizado", "servico", "sascoa-jax"));
        }
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("detail", "Pin invalido"));
    }

    @GetMapping("/veiculos")
    @Operation(summary = "Listar todos os veiculos para o Painel (Tela 3)")
    public ResponseEntity<?> listarTodos(@RequestHeader(value = "x-admin-pin", required = false) String pin) {
        if (!isPinValido(pin)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("detail", "Acesso negado"));
        }
        return ResponseEntity.ok(repository.findAll());
    }

    @PutMapping("/veiculos/{placa}")
    @Operation(summary = "Atualizar etapa, peças, valores e histórico da O.S.")
    public ResponseEntity<?> atualizarVeiculo(
            @PathVariable String placa,
            @RequestHeader(value = "x-admin-pin", required = false) String pin,
            @RequestBody Map<String, Object> payload) {

        if (!isPinValido(pin)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("detail", "Acesso negado"));
        }

        Optional<VeiculoOS> opt = repository.findByPlacaIgnoreCase(placa);
        if (opt.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("detail", "Veículo não encontrado"));
        }

        VeiculoOS v = opt.get();
        String novoStatus = String.valueOf(payload.getOrDefault("status_real", v.getStatusAtual()));
        v.setStatusAtual(novoStatus);
        v.setStatusReal(novoStatus);

        if (payload.containsKey("valor_total")) {
            v.setValorTotal(Double.valueOf(payload.get("valor_total").toString()));
        }

        Map<String, Object> pecas = v.getPecas() != null ? new HashMap<>(v.getPecas()) : new HashMap<>();
        if (payload.containsKey("em_falta")) pecas.put("em_falta", payload.get("em_falta"));
        if (payload.containsKey("item_faltante")) pecas.put("item_faltante", payload.get("item_faltante"));
        v.setPecas(pecas);

        String obs = String.valueOf(payload.getOrDefault("observação_etapa", "Atualizado via Java API"));
        Map<String, Object> novoEvento = new HashMap<>();
        novoEvento.put("etapa", novoStatus);
        novoEvento.put("observacao", obs);
        novoEvento.put("data", Instant.now().toString());
        v.getHistoricoManutencoes().add(novoEvento);

        repository.save(v);
        return ResponseEntity.ok(Map.of("mensagem", "Atualizado com sucesso via Java", "placa", v.getPlaca()));
    }

    @PostMapping("/veiculos")
    @Operation(summary = "Cadastrar novo veículo / O.S.")
    public ResponseEntity<?> cadastrarVeiculo(
            @RequestHeader(value = "x-admin-pin", required = false) String pin,
            @RequestBody Map<String, Object> payload) {

        if (!isPinValido(pin)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("detail", "Acesso negado"));
        }

        VeiculoOS novo = new VeiculoOS();
        novo.setPlaca(String.valueOf(payload.get("placa")).toUpperCase());
        novo.setStatusAtual(String.valueOf(payload.getOrDefault("status_real", "Em Análise")));
        novo.setDescricaoResumida(String.valueOf(payload.getOrDefault("descrição_resumida", "")));
        novo.setValorTotal(0.0);

        novo.setProprietario(Map.of(
                "nome", payload.getOrDefault("nome_proprietario", ""),
                "sobrenome", payload.getOrDefault("sobrenome_proprietario", ""),
                "cpf", payload.getOrDefault("cpf", ""),
                "data_nascimento", payload.getOrDefault("data_nascimento", "")
        ));

        novo.setVeiculo(Map.of(
                "marca", payload.getOrDefault("marca", ""),
                "modelo", payload.getOrDefault("modelo", ""),
                "ano", payload.getOrDefault("ano", 2026)
        ));

        novo.setPecas(Map.of("em_falta", false, "item_faltante", "Nenhuma"));

        repository.save(novo);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("mensagem", "Cadastrado via Java", "placa", novo.getPlaca()));
    }
}

