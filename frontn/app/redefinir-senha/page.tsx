'use client'

import Link from "next/link";
import { useRouter, useSearchParams } from "next/navigation";
import { Suspense, useState } from "react";
import { redefinirSenha } from "../services/authService";
import { mensagemDeErro } from "../services/api";

function FormularioRedefinir() {
    const router = useRouter();
    const [enviando, setEnviando] = useState(false);

    // o link do e-mail traz o token na URL: /redefinir-senha?token=...
    const token = useSearchParams().get("token") ?? "";

    const handleRedefinir = async (evento: React.FormEvent<HTMLFormElement>) => {
        evento.preventDefault();
        const formData = new FormData(evento.currentTarget);
        const novaSenha = formData.get("senha")?.toString() ?? "";
        const confirmacao = formData.get("confirmacao")?.toString() ?? "";

        if (novaSenha !== confirmacao) {
            alert("As senhas não conferem!");
            return;
        }

        setEnviando(true);
        try {
            await redefinirSenha(token, novaSenha);
            alert("Senha redefinida com sucesso! Entre com a nova senha.");
            router.push("/login");
        } catch (err) {
            alert(mensagemDeErro(err, "Não foi possível redefinir a senha."));
        } finally {
            setEnviando(false);
        }
    }

    return (
        <div className="min-h-screen w-full flex items-center justify-center bg-[#1A1917] px-4">
            <div className="w-full max-w-md bg-[#232120] border border-[#3A3733] rounded-2xl shadow-2xl p-8 space-y-6">
                <div className="text-center space-y-2">
                    <h1 className="text-2xl font-bold tracking-tight text-white">Nova senha</h1>
                    <p className="text-sm text-[#9B958B]">Escolha uma nova senha com pelo menos 6 caracteres.</p>
                </div>
                {token === "" ? (
                    <p className="text-center text-sm text-[#C9C4BC]">
                        Link inválido. Solicite a recuperação novamente em{" "}
                        <Link href="/esqueci-senha" className="font-medium text-[#FF7A2E] hover:underline">Esqueci minha senha</Link>.
                    </p>
                ) : (
                    <form onSubmit={handleRedefinir} className="space-y-4">
                        <div className="space-y-2">
                            <label className="block text-sm font-medium text-[#C9C4BC]">Nova senha</label>
                            <input
                                name="senha"
                                type="password"
                                required
                                minLength={6}
                                placeholder="••••••••"
                                className="w-full px-4 py-2.5 bg-[#141312] border border-[#3A3733] rounded-lg text-white placeholder-[#635E57] focus:outline-none focus:ring-2 focus:ring-[#E8590C] focus:border-transparent transition-all"
                            />
                        </div>
                        <div className="space-y-2">
                            <label className="block text-sm font-medium text-[#C9C4BC]">Confirmar nova senha</label>
                            <input
                                name="confirmacao"
                                type="password"
                                required
                                minLength={6}
                                placeholder="••••••••"
                                className="w-full px-4 py-2.5 bg-[#141312] border border-[#3A3733] rounded-lg text-white placeholder-[#635E57] focus:outline-none focus:ring-2 focus:ring-[#E8590C] focus:border-transparent transition-all"
                            />
                        </div>
                        <button
                            type="submit"
                            disabled={enviando}
                            className="w-full py-2.5 px-4 bg-[#E8590C] hover:bg-[#C24509] disabled:opacity-60 text-white font-medium rounded-lg shadow-lg shadow-orange-950/40 transition-all duration-200"
                        >
                            {enviando ? "Salvando..." : "Redefinir senha"}
                        </button>
                    </form>
                )}
                <Link href="/login" className="block text-center text-sm font-medium text-[#9B958B] hover:text-[#E8590C] transition-colors">
                    ← Voltar ao login
                </Link>
            </div>
        </div>
    );
}

export default function RedefinirSenha() {
    // useSearchParams exige um limite de Suspense no Next
    return (
        <Suspense fallback={null}>
            <FormularioRedefinir />
        </Suspense>
    );
}
