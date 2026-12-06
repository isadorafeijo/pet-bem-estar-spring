package br.edu.ifrs.petbemestar.service;

import java.time.DayOfWeek;
import java.util.List;

import org.springframework.stereotype.Service;

import br.edu.ifrs.petbemestar.dao.AtendimentoDAO;
import br.edu.ifrs.petbemestar.dominio.Atendimento;
import br.edu.ifrs.petbemestar.dominio.SituacaoAgendamento;
import br.edu.ifrs.petbemestar.dominio.TipoServico;

@Service
public class AtendimentoService {

	private final AtendimentoDAO dao;

	public AtendimentoService(AtendimentoDAO dao) {
		this.dao = dao;
	}

	public void salvar(Atendimento atendimento) {
		conferirRegras(atendimento, null);
		dao.salvar(atendimento);
	}

	public List<Atendimento> listarTodos() {
		return dao.listarTodos();
	}

	public Atendimento buscarPorId(Long id) {
		return dao.buscarPorId(id);
	}

	public Atendimento atualizar(Long id, Atendimento dados) {
		conferirRegras(dados, id);
		return dao.atualizar(id, dados);
	}
	
	private void conferirRegras(Atendimento atendimento, Long idDoProprio) {
		conferirDiaDaConsulta(atendimento);
		conferirHorarioLivre(atendimento, idDoProprio);
	}

	private void conferirDiaDaConsulta(Atendimento atendimento) {
		if (atendimento.getTipoServico() != TipoServico.CONSULTA_VETERINARIA) {
			return;
		}
		DayOfWeek dia = atendimento.getDataHora().getDayOfWeek();
		if (dia != DayOfWeek.TUESDAY && dia != DayOfWeek.THURSDAY && dia != DayOfWeek.SATURDAY) {
			throw new RegraDeNegocioException(
					"A consulta veterinária só pode ser marcada às terças, quintas e sábados, "
					+ "que são os dias em que a Dra. Fernanda atende.");
		}
	}

	private void conferirHorarioLivre(Atendimento atendimento, Long idDoProprio) {
		if (atendimento.getSituacao() == SituacaoAgendamento.DESMARCADO) {
			return;
		}
		for (Atendimento outro : dao.listarOcupados(atendimento.getDataHora())) {
			if (!outro.getId().equals(idDoProprio)) {
				throw new RegraDeNegocioException(
						"Já existe um atendimento marcado para este dia e horário. Escolha outro horário.");
			}
		}
	}
}
