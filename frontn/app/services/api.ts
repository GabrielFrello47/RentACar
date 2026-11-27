'use client'

import axios, { isAxiosError } from "axios";
import { logout } from "../redux/slices/authSlice";

const api = axios.create({
    baseURL: process.env.NEXT_PUBLIC_API_URL ?? "http://localhost:8080"
});

// So o que os interceptores precisam da store (evita o ciclo de imports api <-> store).
interface StoreAuth {
    getState: () => { auth: { token: string } };
    dispatch: (acao: ReturnType<typeof logout>) => unknown;
}

let storeAuth: StoreAuth | null = null;

/** Chamada uma vez por redux/store.ts: liga os interceptores a store do Redux. */
export function conectarStore(store: StoreAuth) {
    storeAuth = store;
}

// Interceptor de REQUISICAO: injeta o token JWT, buscado da STORE do Redux, em toda requisicao.
// (se a chamada ja traz o header Authorization, como no login, ele e respeitado)
api.interceptors.request.use(
    (config) => {
        const token = storeAuth?.getState().auth.token;

        if (token && !config.headers.Authorization) {
            config.headers.Authorization = `Bearer ${token}`;
        }

        return config;
    }
);

// Interceptor de RESPOSTA: 401 (token vencido/invalido) -> despacha o logout no Redux.
// A tela de login aparece sozinha porque o layout renderiza condicionalmente pelo estado de auth.
api.interceptors.response.use(
    (resposta) => resposta,
    (erro) => {
        if (isAxiosError(erro) && erro.response?.status === 401) {
            storeAuth?.dispatch(logout());
        }
        return Promise.reject(erro);
    }
);

/** Texto de erro devolvido pela API (ex.: "CPF Invalido!") ou uma mensagem padrao. */
export function mensagemDeErro(erro: unknown, padrao: string): string {
    if (isAxiosError(erro) && typeof erro.response?.data === "string" && erro.response.data.trim() !== "") {
        return erro.response.data;
    }
    return padrao;
}

export default api;
