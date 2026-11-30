import { Endereco } from "../types/endereco";
import api from "./api";

// O front chama o NOSSO back, e o back consulta o ViaCEP (integracao externa fica no backend)
export async function buscarEnderecoPorCep(cep: string): Promise<Endereco> {
    return (await api.get<Endereco>("/endereco/" + cep)).data;
}
