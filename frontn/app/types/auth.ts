import { Usuario } from "./usuario"

export interface LoginResponse {
    token: string
}

// Estado global de autenticacao: vive SO na store do Redux (memoria). Nao ha cookie nem localStorage.
export interface AuthState {
    usuario: Usuario | null
    token: string
}
