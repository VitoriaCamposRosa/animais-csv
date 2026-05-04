package model;

/**
 * Entidade que representa um Animal real catalogado pela IUCN (Lista Vermelha)
 * 
 * Campos do CSV:
 *  id, nome, especie, habitat, peso_kg, status_conservacao
 * 
 * Construtores cobrem todas as combinações parciais de campos, do mínimo (só id) até o registro completo (6 campos)
 * 
 * Cada construtor chama o anteriro com this(...), evitando repetição de código
 */

public class Animal {

    private int id;
    private String nome;
    private String especie;
    private String habitat;
    private double pesoKg;
    private String statusConservacao;

    // ______________________________________________________________
    // Construtor 1 - apenas id
    // Linha CSV com só o id preenchido
   // ______________________________________________________________

    public Animal(int id) {
        this.id = id;
        this.nome = "Desconhecido";
        this.especie = "Desconhecido";
        this.habitat = "Desconhecido";
        this.pesoKg = 0.0;
        this.statusConservacao = "Desconhecido";
    }

    // ______________________________________________________________
    // Construtor 2 - id + nome
    // ______________________________________________________________

    public Animal(int id, String nome) {
        this(id);
        this.nome = nome;
    }

    // ______________________________________________________________
    // Construtor 3 - id + nome + especie
    // ______________________________________________________________
    public Animal(int id, String nome, String especie) {
        this(id, nome);
        this.especie = especie;
    }

    // ______________________________________________________________
    // Construtor 4 - id + nome + especie + habitat
    // ______________________________________________________________

    public Animal(int id, String nome, String especie, String habitat) {
        this(id, nome, especie);
        this.habitat = habitat;
    }

    // ______________________________________________________________
    // Construtor 5 — id + nome + especie + habitat + pesoKg
    // ______________________________________________________________

    public Animal(int id, String nome, String especie, String habitat, double pesoKg) {
        this(id, nome, especie, habitat);
        this.pesoKg = pesoKg;
    }
    
    // ______________________________________________________________
    // Construtor 6 — COMPLETO (todos os campos)
    // ______________________________________________________________

    public Animal(int id, String nome, String especie, String habitat, double pesoKg, String statusConservacao) {
        this(id, nome, especie, habitat, pesoKg);
        this.statusConservacao = statusConservacao;
    }

    // ______________________________________________________________
    // Getters
    // ______________________________________________________________

    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getEspecie() {
        return especie;
    }

    public String getHabitat() {
        return habitat;
    }

    public double getPesoKg() {
        return pesoKg;
    }

    public String getStatusConservacao() {
        return statusConservacao;
    }

    // ______________________________________________________________
    // Conta quantos atributos foram efetivamente preenchidos no CSV.
    // Usado no relatório de importação
    // ______________________________________________________________
    
    public int contarAtributosPreenchidos() {
        int count = 1; // id sempre presente
        if (!nome.equals("Desconhecido")) count++;
        if (!especie.equals("Desconhecido")) count++;
        if (!habitat.equals("Desconhecido")) count++;
        if (pesoKg != 0.0) count++;
        if (!statusConservacao.equals("Desconhecido")) count++;
        return count;
    }

    @Override
    public String toString() {
        return String.format(
            "Animal{id=%d, nome='%s', especie='%s', habitat='%s', peso=%.2f kg, status='%s'}",
            id, nome, especie, habitat, pesoKg, statusConservacao
        );
    }
}