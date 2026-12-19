package processo.controller;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

import processo.controller.dtos.TribunalDto;
import processo.exception.TribunalException;
import processo.model.Tribunal;

public class TribunalController implements Serializable {

	private static final long serialVersionUID = 8276240879257937641L;

	private Map<String, Tribunal> tribunais;
	
	public TribunalController() {
		tribunais = new TreeMap<>();
	}
	
	public void addTribunal(TribunalDto tribunalDto) throws TribunalException {
		
		if (getTribunalBySigla(tribunalDto.getSigla()) != null) {
			throw new TribunalException(
					"Tribunal com Sigla informada já existente: " + tribunalDto.getSigla());
		}
		
		Tribunal tribunal = new Tribunal(
				tribunalDto.getSigla(), 
				tribunalDto.getDescricao(),
				tribunalDto.getSecao());
		
		tribunais.put(tribunal.getSigla(), tribunal);
		
		MainController.save();
	}

	public List<TribunalDto> getTribunalDtoList() {
				
		List<TribunalDto> tribunalDtoList = new ArrayList<>();

		for (Tribunal tribunal : tribunais.values()) {
			tribunalDtoList.add(
					new TribunalDto(
							tribunal.getSigla(), 
							tribunal.getDescricao(), 
							tribunal.getSecao()
					)
			);
		}
				
		return tribunalDtoList;
	}
	
	public TribunalDto getTribunalDtoBySigla(String sigla) {
		
		TribunalDto tribunalDto;
		
		Tribunal tribunal = tribunais.get(sigla);
		
		if (tribunal == null) {
			return null;
		}
		
		tribunalDto = new TribunalDto(
				tribunal.getSigla(), 
				tribunal.getDescricao(), 
				tribunal.getSecao());
		
		return tribunalDto;
	}
	
	protected Tribunal getTribunalBySigla(String sigla) {
		return tribunais.get(sigla);
	}

}
