import { configureStore } from "@reduxjs/toolkit";
import authReducer from "./slices/authSlice"
import veiculosReducer from "./slices/veiculosSlice"
import { conectarStore } from "../services/api";

export const store = configureStore({
    reducer: {
        auth: authReducer,
        veiculos: veiculosReducer
    }
});

// liga os interceptores do Axios a esta store (le o token dela e despacha o logout nela)
conectarStore(store);

export type RootState = ReturnType<typeof store.getState>;
export type AppDispatch = typeof store.dispatch;
