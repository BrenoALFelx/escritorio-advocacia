package processo.controller;

import processo.controller.dtos.TribunalDto;
import processo.exception.TribunalException;

public class TribunalControllerTest {
	
	public static void main(String[] args) {
		
		TribunalController tribunalController = new TribunalController();
		
		TribunalDto tribunalDto;
		
		System.out.println("\nCriando TRT1");
		try {
			tribunalDto = new TribunalDto("TRT1", "Tribunal Regional do Trabalho", "1a regional");
			tribunalController.addTribunal(tribunalDto);
			System.out.println(tribunalController.getTribunalBySigla("TRT1"));
		} catch (TribunalException e) {
			System.out.println(e.getMessage());
		}
		
		System.out.println("\nCriando TRT2");
		try {
			tribunalDto = new TribunalDto("TRT2", "Tribunal Regional do Trabalho", "");
			tribunalController.addTribunal(tribunalDto);
			System.out.println(tribunalController.getTribunalBySigla("TRT2"));
		} catch (TribunalException e) {
			System.out.println(e.getMessage());
		}
		
		System.out.println("\nRecriando TRT1");
		try {
			tribunalDto = new TribunalDto("TRT1", "Tribunal Regional do Trabalho", "1a Regional");
			tribunalController.addTribunal(tribunalDto);
			System.out.println(tribunalController.getTribunalBySigla("TRT2"));
		} catch (TribunalException e) {
			System.out.println(e.getMessage());
		}
		
	}

}
