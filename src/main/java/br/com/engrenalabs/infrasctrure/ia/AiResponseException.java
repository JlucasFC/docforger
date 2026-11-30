package br.com.engrenalabs.infrasctrure.ia;

/** Falha de formato, sem armazenar ou imprimir a resposta bruta do provedor. */
public class AiResponseException extends IllegalStateException {
    public AiResponseException(String message) { super(message); }
}
