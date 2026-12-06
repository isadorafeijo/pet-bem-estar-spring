package br.edu.ifrs.petbemestar.dao;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.stereotype.Repository;

import br.edu.ifrs.petbemestar.dominio.Atendimento;
import br.edu.ifrs.petbemestar.dominio.SituacaoAgendamento;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.transaction.Transactional;

@Repository
@Transactional
public class AtendimentoDAOJPA implements AtendimentoDAO {

	@PersistenceContext
	private EntityManager em;

	@Override
	public void salvar(Atendimento atendimento) {
		em.persist(atendimento);
	}

	@Override
	public Atendimento buscarPorId(Long id) {
		return em.find(Atendimento.class, id);
	}

	@Override
	public List<Atendimento> listarTodos() {
		return em.createQuery("SELECT a FROM Atendimento a JOIN FETCH a.pet ORDER BY a.dataHora DESC",
				Atendimento.class).getResultList();
	}

	@Override
	public Atendimento atualizar(Long id, Atendimento dados) {
		Atendimento existente = em.find(Atendimento.class, id);
		if (existente == null) {
			return null;
		}
		existente.setPet(dados.getPet());
		existente.setTipoServico(dados.getTipoServico());
		existente.setDataHora(dados.getDataHora());
		existente.setValor(dados.getValor());
		existente.setSituacao(dados.getSituacao());
		return em.merge(existente);
	}
	
	@Override
	public List<Atendimento> listarOcupados(LocalDateTime dataHora) {
		return em.createQuery(
				"SELECT a FROM Atendimento a WHERE a.dataHora = :dataHora AND a.situacao <> :desmarcado",
				Atendimento.class)
				.setParameter("dataHora", dataHora)
				.setParameter("desmarcado", SituacaoAgendamento.DESMARCADO)  //aqui ele ignora o desmarcado, assim deixando o horario livre
				.getResultList();
	}
	
	@Override
	public List<Atendimento> listarPorPet(Long idPet) { //historico do pet
		return em.createQuery("SELECT a FROM Atendimento a WHERE a.pet.id = :idPet ORDER BY a.dataHora DESC",
				Atendimento.class)
				.setParameter("idPet", idPet)
				.getResultList();
	}
	
	@Override
	public BigDecimal somarRealizadosEntre(LocalDateTime inicio, LocalDateTime fim) { //só entra valores depois que atendimeno for REALIZADO
		return em.createQuery(
				"SELECT SUM(a.valor) FROM Atendimento a "
				+ "WHERE a.situacao = :realizado AND a.dataHora >= :inicio AND a.dataHora < :fim",
				BigDecimal.class)
				.setParameter("realizado", SituacaoAgendamento.REALIZADO)
				.setParameter("inicio", inicio)
				.setParameter("fim", fim)
				.getSingleResult();
	}
}
