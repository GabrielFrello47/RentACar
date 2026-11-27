'use client'

import Link from "next/link";
import { useState } from "react";
import { esqueciSenha } from "../services/authService";
import { mensagemDeErro } from "../services/api";

export default function EsqueciSenha() {
    const [enviando, setEnviando] = useState(false);
    const [mensagem, setMensagem] = useState("");

    const handleEnviar = async (evento: React.FormEvent<HTMLFormElement>) => {
        evento.preventDefault();
        const email = new FormData(evento.currentTarget).get("email")?.toString() ?? "";

        setEnviando(true);
        try {
            setMensagem(await esqueciSenha(email));
        } catch (err) {
            setMensagem(mensagemDeErro(err, "Não foi possível enviar o e-mail. Tente novamente."));
        } finally {
            setEnviando(false);
        }
    }

    return (
        <div className="min-h-screen w-full flex items-center justify-center bg-[#1A1917] px-4">
            <div className="w-full max-w-md bg-[#232120] border border-[#3A3733] rounded-2xl shadow-2xl p-8 space-y-6">
                <div className="text-center space-y-2">
                    <h1 className="text-2xl font-bold tracking-tight text-white">Recuperar senha</h1>
                    <p className="text-sm text-[#9B958B]">Informe o e-mail da sua conta e enviaremos um link para criar uma nova senha.</p>
                </div>
                <form onSubmit={handleEnviar} className="space-y-4">
                    <div className="space-y-2">
                        <label className="block text-sm font-medium text-[#C9C4BC]">E-Mail</label>
                        <input
                            name="email"
                            type="email"
                            required
                            placeholder="seu@email.com"
                            className="w-full px-4 py-2.5 bg-[#141312] border border-[#3A3733] rounded-lg text-white placeholder-[#635E57] focus:outline-none focus:ring-2 focus:ring-[#E8590C] focus:border-transparent transition-all"
                        />
                    </div>
                    <button
                        type="submit"
                        disabled={enviando}
                        className="w-full py-2.5 px-4 bg-[#E8590C] hover:bg-[#C24509] disabled:opacity-60 text-white font-medium rounded-lg shadow-lg shadow-orange-950/40 transition-all duration-200"
                    >
                        {enviando ? "Enviando..." : "Enviar link"}
                    </button>
                </form>
                {mensagem && <p className="text-center text-sm text-[#C9C4BC]">{mensagem}</p>}
                <Link href="/login" className="block text-center text-sm font-medium text-[#9B958B] hover:text-[#E8590C] transition-colors">
                    ← Voltar ao login
                </Link>
            </div>
        </div>
    );
}
