import { createAsyncThunk, createSlice, PayloadAction } from "@reduxjs/toolkit";
import { Veiculo } from "@/app/types/veiculo";
import { buscarListaVeiculos } from "@/app/services/veiculoService";
import { mensagemDeErro } from "@/app/services/api";
import { logout } from "./authSlice";

// Segunda funcionalidade no Redux: lista de veiculos + filtro de situacao da tela "Gestao de veiculos".
export type FiltroStatus = "TODOS" | "DISPONIVEL" | "ALUGADO" | "EM_MANUTENCAO";

interface VeiculosState {
    lista: Veiculo[]
    filtroStatus: FiltroStatus
    carregando: boolean
}

const initialState: VeiculosState = {
    lista: [],
    filtroStatus: "TODOS",
    carregando: false
}

// thunk: busca os veiculos na API (pela camada de service) e entrega o resultado ao reducer
export const carregarVeiculos = createAsyncThunk<Veiculo[], void, { rejectValue: string }>(
    "veiculos/carregar",
    async (_, { rejectWithValue }) => {
        try {
            return await buscarListaVeiculos();
        } catch (erro) {
            return rejectWithValue(mensagemDeErro(erro, "Erro ao carregar dados!"));
        }
    }
);

const veiculosSlice = createSlice({
    name: 'veiculos',
    initialState,
    reducers: {
        definirFiltroStatus: (state, action: PayloadAction<FiltroStatus>) => {
            state.filtroStatus = action.payload;
        }
    },
    extraReducers: (builder) => {
        builder
            .addCase(carregarVeiculos.pending, (state) => {
                state.carregando = true;
            })
            .addCase(carregarVeiculos.fulfilled, (state, action) => {
                state.lista = action.payload;
                state.carregando = false;
            })
            .addCase(carregarVeiculos.rejected, (state) => {
                state.carregando = false;
            })
            // ao sair, nada do usuario anterior fica na memoria
            .addCase(logout, () => initialState);
    }
});

export const { definirFiltroStatus } = veiculosSlice.actions;
export default veiculosSlice.reducer;
