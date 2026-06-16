import { configureStore } from '@reduxjs/toolkit'; {/*configureStore is a function that is used to create a store*/ }
import authReducer from './authSlice'; {/*authSlice is a reducer that is used to manage the authentication state*/ }

export const store = configureStore({
  reducer: {
    auth: authReducer,
  },
}); {/*store is a central place where all the state is stored*/ }
