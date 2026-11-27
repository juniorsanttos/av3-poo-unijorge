package br.unijorge.urnacidada.model;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;

/**
 * ABSTRAÇÃO: representa o que todo candidato tem em comum. Não pode ser instanciada;
 * só as subclasses (CandidatoProporcional e CandidatoMajoritario) viram objetos.
 *
 * ENCAPSULAMENTO: todos os atributos são privados. O número e o cargo identificam o
 * candidato e não mudam depois de criado (só getter); nome e partido têm setter com validação.
 */
public abstract class Candidato {

    private final Cargo cargo;
    private final String numero;
    private String nome;
    private String partido;

    protected Candidato(Cargo cargo, String numero, String nome, String partido) {
        if (cargo == null) {
            throw new IllegalArgumentException("O cargo é obrigatório.");
        }
        this.cargo = cargo;
        this.numero = validarNumero(cargo, numero);
        setNome(nome);
        setPartido(partido);
    }

    private static String validarNumero(Cargo cargo, String numero) {
        int digitos = cargo.getQuantidadeDigitos();
        if (numero == null || !numero.matches("\\d{" + digitos + "}")) {
            throw new IllegalArgumentException(
                    "O número de " + cargo.getNome() + " deve ter exatamente " + digitos + " dígitos.");
        }
        return numero;
    }

    /** POLIMORFISMO: cada subclasse informa o seu tipo de candidatura. */
    public abstract TipoCargo getTipo();

    /** POLIMORFISMO: cada subclasse monta o texto exibido na tela da urna do seu jeito. */
    public abstract String getDescricaoNaUrna();

    /** Dados para gravar no banco. Subclasses acrescentam seus campos próprios (sobrescrita). */
    public Map<String, Object> toMap() {
        Map<String, Object> dados = new LinkedHashMap<>();
        dados.put("cargo", cargo.name());
        dados.put("tipo", getTipo().name());
        dados.put("numero", numero);
        dados.put("nome", nome);
        dados.put("partido", partido);
        return dados;
    }

    /** Identificador único (também usado como id do documento no Firestore). */
    public String getId() {
        return cargo.name() + "_" + numero;
    }

    public Cargo getCargo() {
        return cargo;
    }

    public String getNumero() {
        return numero;
    }

    public String getNome() {
        return nome;
    }

    public final void setNome(String nome) {
        if (nome == null || nome.isBlank()) {
            throw new IllegalArgumentException("O nome do candidato é obrigatório.");
        }
        this.nome = nome.trim();
    }

    public String getPartido() {
        return partido;
    }

    public final void setPartido(String partido) {
        if (partido == null || partido.isBlank()) {
            throw new IllegalArgumentException("O partido do candidato é obrigatório.");
        }
        this.partido = partido.trim();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Candidato)) return false;
        Candidato outro = (Candidato) o;
        return cargo == outro.cargo && numero.equals(outro.numero);
    }

    @Override
    public int hashCode() {
        return Objects.hash(cargo, numero);
    }

    @Override
    public String toString() {
        return getDescricaoNaUrna() + " [" + numero + "]";
    }
}
