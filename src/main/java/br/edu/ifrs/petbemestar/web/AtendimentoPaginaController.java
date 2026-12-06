package br.edu.ifrs.petbemestar.web;

import java.time.LocalDate;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import br.edu.ifrs.petbemestar.dominio.Atendimento;
import br.edu.ifrs.petbemestar.dominio.Pet;
import br.edu.ifrs.petbemestar.dominio.SituacaoAgendamento;
import br.edu.ifrs.petbemestar.dominio.TipoServico;
import br.edu.ifrs.petbemestar.service.AtendimentoService;
import br.edu.ifrs.petbemestar.service.PetService;
import br.edu.ifrs.petbemestar.service.RegraDeNegocioException;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/paginas/atendimentos")
public class AtendimentoPaginaController {

	private final AtendimentoService service;
	private final PetService petService;

	public AtendimentoPaginaController(AtendimentoService service, PetService petService) {
		this.service = service;
		this.petService = petService;
	}

	private void carregarOpcoes(Model model) {
		model.addAttribute("pets", petService.listarTodos());
		model.addAttribute("tipos", TipoServico.values());
		model.addAttribute("situacoes", SituacaoAgendamento.values());
	}

	private boolean validarPet(Atendimento atendimento, BindingResult resultado) {
		if (atendimento.getPet() == null || atendimento.getPet().getId() == null) {
			resultado.rejectValue("pet", "pet.obrigatorio", "Selecione o bicho.");
			return false;
		}
		Pet pet = petService.buscarPorId(atendimento.getPet().getId());
		if (pet == null) {
			resultado.rejectValue("pet", "pet.invalido", "O bicho selecionado não foi encontrado.");
			return false;
		}
		atendimento.setPet(pet);
		return true;
	}

	@GetMapping
	public String listar(Model model) {
		model.addAttribute("atendimentos", service.listarTodos());
		return "atendimentos/lista";
	}

	@GetMapping("/novo")
	public String novo(Model model) {
		model.addAttribute("atendimento", new Atendimento());
		carregarOpcoes(model);
		return "atendimentos/formulario";
	}

	@PostMapping("/novo")
	public String cadastrar(@Valid @ModelAttribute("atendimento") Atendimento atendimento,
			BindingResult resultado, Model model) {
		if (!resultado.hasErrors()) {
			validarPet(atendimento, resultado);
		}
		if (resultado.hasErrors()) {
			carregarOpcoes(model);
			return "atendimentos/formulario";
		}
		try {
			service.salvar(atendimento);
			return "redirect:/paginas/atendimentos";
		} catch (RegraDeNegocioException e) {
			model.addAttribute("erro", e.getMessage());
			carregarOpcoes(model);
			return "atendimentos/formulario";
		}
	}

	@GetMapping("/editar/{id}")
	public String editar(@PathVariable Long id, Model model) {
		Atendimento atendimento = service.buscarPorId(id);
		if (atendimento == null) {
			return "redirect:/paginas/atendimentos";
		}
		model.addAttribute("atendimento", atendimento);
		carregarOpcoes(model);
		return "atendimentos/formulario";
	}

	@PostMapping("/editar/{id}")
	public String atualizar(@PathVariable Long id, @Valid @ModelAttribute("atendimento") Atendimento atendimento,
			BindingResult resultado, Model model) {
		if (service.buscarPorId(id) == null) {
			return "redirect:/paginas/atendimentos";
		}
		if (!resultado.hasErrors()) {
			validarPet(atendimento, resultado);
		}
		if (resultado.hasErrors()) {
			carregarOpcoes(model);
			return "atendimentos/formulario";
		}
		try {
			service.atualizar(id, atendimento);
			return "redirect:/paginas/atendimentos";
		} catch (RegraDeNegocioException e) {
			model.addAttribute("erro", e.getMessage());
			carregarOpcoes(model);
			return "atendimentos/formulario";
		}
	}
	
	@GetMapping("/faturamento")
	public String faturamento(Model model) {
		model.addAttribute("total", service.faturamentoDoMes());
		model.addAttribute("hoje", LocalDate.now());
		return "atendimentos/faturamento";
	}
	
	@GetMapping("/iniciar/{id}")
	public String telaIniciar(@PathVariable Long id, Model model) {
		Atendimento atendimento = service.buscarPorId(id);
		if (atendimento == null) {
			return "redirect:/paginas/atendimentos";
		}
		model.addAttribute("atendimento", atendimento);
		return "atendimentos/iniciar";
	}

	@PostMapping("/iniciar/{id}")
	public String iniciar(@PathVariable Long id, @RequestParam(defaultValue = "false") boolean confirmouLeitura, RedirectAttributes atributos, Model model) {
		try {
			service.iniciar(id, confirmouLeitura);
			atributos.addFlashAttribute("mensagem", "Atendimento iniciado.");
			return "redirect:/paginas/atendimentos";
		} catch (RegraDeNegocioException e) {
			Atendimento atendimento = service.buscarPorId(id);
			if (atendimento == null) {
				atributos.addFlashAttribute("erro", e.getMessage());
				return "redirect:/paginas/atendimentos";
			}
			model.addAttribute("atendimento", atendimento);
			model.addAttribute("erro", e.getMessage());
			return "atendimentos/iniciar";
		}
	}
}
