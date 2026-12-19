package processo.model;

import processo.exception.TribunalException;

public class TribunalTest {
	
	public static void main(String[] args) {
		
		Tribunal tribunal1;
		
		try {
			tribunal1 = new Tribunal("TRT1", "Tribual Regional do Trabalho", "1a Regional");
			System.out.println("Tribunal: " + tribunal1);
			
		} catch (TribunalException e) {
			System.out.println("Erro na criacao de Tribunal: " + e.getMessage());	
		}
		
		try {
			tribunal1 = new Tribunal("", "Tribual Regional do Trabalho", "1a Regional");
			System.out.println("Tribunal: " + tribunal1);
			
		} catch (TribunalException e) {
			System.out.println("Erro na criacao de Tribunal: " + e.getMessage());	
		}
		
		try {
			tribunal1 = new Tribunal("TRT2", "", "2a Regional");
			System.out.println("Tribunal: " + tribunal1);
			
		} catch (TribunalException e) {
			System.out.println("Erro na criacao de Tribunal: " + e.getMessage());	
		}

		try {
			tribunal1 = new Tribunal("TRT3", "Tribual Regional do Trabalho", "");
			System.out.println("Tribunal: " + tribunal1);
			
		} catch (TribunalException e) {
			System.out.println("Erro na criacao de Tribunal: " + e.getMessage());	
		}

	}

}
