package com.sasx.sascoa_jax.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;
import org.springframework.data.mongodb.core.mapping.Field;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Document(collection = "${app.mongodb.collection:veiculos}")
public class VeiculoOS {

    @Id
    private String id;
    private String placa;
    private String os;

    @Field("status_atual")
    @JsonProperty("status_atual")
    private String statusAtual;

    @Field("status_real")
    @JsonProperty("status_real")
    private String statusReal;

    @Field("descricao_resumida")
    @JsonProperty("descricao_resumida")
    private String descricaoResumida;

    @Field("valor_total")
    @JsonProperty("valor_total")
    private Double valorTotal;

    private Map<String, Object> proprietario;
    private Map<String, Object> veiculo;
    private Map<String, Object> pecas;

    @Field("historico_manutencoes")
    @JsonProperty("historico_manutencoes")
    private List<Map<String, Object>> historicoManutencoes = new ArrayList<>();

    // Getters e Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getPlaca() { return placa; }
    public void setPlaca(String placa) { this.placa = placa; }

    public String getOs() { return os; }
    public void setOs(String os) { this.os = os; }

    public String getStatusAtual() { return statusAtual != null ? statusAtual : statusReal; }
    public void setStatusAtual(String statusAtual) { this.statusAtual = statusAtual; }

    public String getStatusReal() { return statusReal; }
    public void setStatusReal(String statusReal) { this.statusReal = statusReal; }

    public String getDescricaoResumida() { return descricaoResumida; }
    public void setDescricaoResumida(String descricaoResumida) { this.descricaoResumida = descricaoResumida; }

    public Double getValorTotal() { return valorTotal; }
    public void setValorTotal(Double valorTotal) { this.valorTotal = valorTotal; }

    public Map<String, Object> getProprietario() { return proprietario; }
    public void setProprietario(Map<String, Object> proprietario) { this.proprietario = proprietario; }

    public Map<String, Object> getVeiculo() { return veiculo; }
    public void setVeiculo(Map<String, Object> veiculo) { this.veiculo = veiculo; }

    public Map<String, Object> getPecas() { return pecas; }
    public void setPecas(Map<String, Object> pecas) { this.pecas = pecas; }

    public List<Map<String, Object>> getHistoricoManutencoes() { return historicoManutencoes; }
    public void setHistoricoManutencoes(List<Map<String, Object>> historicoManutencoes) { this.historicoManutencoes = historicoManutencoes; }
}
