package br.edu.ifrs.petbemestar.dao;

import java.time.LocalDateTime;
import java.util.List;

import br.edu.ifrs.petbemestar.dominio.Atendimento;

public interface AtendimentoDAO {

	void salvar(Atendimento atendimento);
	Atendimento buscarPorId(Long id);
	List<Atendimento> listarTodos();
	Atendimento atualizar(Long id, Atendimento dados);
	List<Atendimento> listarOcupados(LocalDateTime dataHora);
}
