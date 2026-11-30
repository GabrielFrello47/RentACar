// Resposta do back (GET /endereco/{cep}), que consulta a API externa do ViaCEP
export interface Endereco {
    cep: string;
    logradouro: string;
    bairro: string;
    cidade: string;
    uf: string;
}
