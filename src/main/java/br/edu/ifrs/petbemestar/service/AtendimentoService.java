package br.edu.ifrs.petbemestar.service;

import java.util.List;

import org.springframework.stereotype.Service;

import br.edu.ifrs.petbemestar.dao.AtendimentoDAO;
import br.edu.ifrs.petbemestar.dominio.Atendimento;

@Service
public class AtendimentoService {

	private final AtendimentoDAO dao;

	public AtendimentoService(AtendimentoDAO dao) {
		this.dao = dao;
	}

	public void salvar(Atendimento atendimento) {
		dao.salvar(atendimento);
	}

	public List<Atendimento> listarTodos() {
		return dao.listarTodos();
	}

	public Atendimento buscarPorId(Long id) {
		return dao.buscarPorId(id);
	}

	public Atendimento atualizar(Long id, Atendimento dados) {
		return dao.atualizar(id, dados);
	}
}
