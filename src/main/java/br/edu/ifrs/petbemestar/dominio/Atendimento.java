package br.edu.ifrs.petbemestar.dominio;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.format.annotation.DateTimeFormat;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

@Entity
public class Atendimento {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@NotNull(message = "Informe a data e a hora!")
	@DateTimeFormat(pattern = "yyyy-MM-dd'T'HH:mm")
	private LocalDateTime dataHora;

	@NotNull(message = "Informe o tipo de serviço")
	@Enumerated(EnumType.STRING)
	private TipoServico tipoServico;

	@NotNull(message = "Informe o valor.")
	@Positive(message = "O valor deve ser maior que zero.")
	private BigDecimal valor;
	
	@NotNull(message = "Informe a situação")
	@NotNull
	@Enumerated(EnumType.STRING)
	private SituacaoAgendamento situacao;

	@NotNull(message = "Selecione o bicho.")
	@ManyToOne(optional = false)
	@JoinColumn(name = "pet_id", nullable = false)
	private Pet pet;

	public Atendimento() {
		this.situacao = SituacaoAgendamento.MARCADO;  //todo atendimento novo já recebe o marcado
	}

	public Atendimento(LocalDateTime dataHora, TipoServico tipoServico) {
		this.dataHora = dataHora;
		this.tipoServico = tipoServico;
		this.situacao = SituacaoAgendamento.MARCADO;
	}

	public Long getId() {
		return id;
	}

	public void setId(Long id) {
		this.id = id;
	}

	public LocalDateTime getDataHora() {
		return dataHora;
	}

	public void setDataHora(LocalDateTime dataHora) {
		this.dataHora = dataHora;
	}

	public TipoServico getTipoServico() {
		return tipoServico;
	}

	public void setTipoServico(TipoServico tipoServico) {
		this.tipoServico = tipoServico;
	}

	public BigDecimal getValor() {
		return valor;
	}

	public void setValor(BigDecimal valor) {
		this.valor = valor;
	}

	public SituacaoAgendamento getSituacao() {
		return situacao;
	}

	public void setSituacao(SituacaoAgendamento situacao) {
		this.situacao = situacao;
	}

	public Pet getPet() {
		return pet;
	}

	public void setPet(Pet pet) {
		this.pet = pet;
	}

}
