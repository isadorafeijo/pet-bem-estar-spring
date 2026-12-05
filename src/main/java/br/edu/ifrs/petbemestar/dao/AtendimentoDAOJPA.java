package br.edu.ifrs.petbemestar.dao;

import java.util.List;

import org.springframework.stereotype.Repository;

import br.edu.ifrs.petbemestar.dominio.Atendimento;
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
}
