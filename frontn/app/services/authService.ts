import { LoginResponse } from "../types/auth";
import api from "./api";

export async function loginBack(email: string, senha: string): Promise<LoginResponse> {
    const loginResposta = await api.post<LoginResponse>("/auth/login", { email: email, senha: senha });
    return loginResposta.data;
}

// Recuperacao de senha: a API envia um link por e-mail (resposta sempre igual, exista ou nao o e-mail)
export async function esqueciSenha(email: string): Promise<string> {
    return (await api.post<string>("/auth/esqueci-senha", { email })).data;
}

export async function redefinirSenha(token: string, novaSenha: string): Promise<string> {
    return (await api.post<string>("/auth/redefinir-senha", { token, novaSenha })).data;
}
