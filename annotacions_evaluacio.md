# Ficha de anotaciones 
### Este archivo mayormente es para explicar correctamente que partes justifican el código. Pese a ser
### opcional, por como hemos hecho los tests quizás algunas cosas eran dificiles de ver directamente pese a estar allí.

***

## Statement Coverage 

TODO

***

## Desicion Coverage

TODO (Alejandro informacion por rellenar)

***

## Condition Coverage

TODO (Alejandro informacion por rellenar)

***

## Path Coverage

Jugador.jugarCarta cumple sus 6 caminos 

|Camino|Test|
|-----|-----|
|No ha robado|testJugarCartaSinHaberRobadoLanzaExcepcion|
|Carta que no está en la mano|testJugarCartaQueNoEstaEnLaManoLanzaExcepcion|
|Energía insuficiente|testJugarCartaSegunCosteYEnergia|
|Fila fuera del tablero|testJugarCartaLanzaExcepcionSiLaFilaEstaFueraDelTablero|
|Casilla ocupada|testJugarCartaEnCasillaOcupadaLanzaExcepcionYNoCobraEnergia|
|Éxito|testJugarSacrificioGratisLoColocaEnLaColumnaInicialDelJugador1 y testJugarCartaSegunCosteYEnergia|

***

## Loop testing

Constructor de mazo efectua el loop testing con un test parametrizado (testConstructorCreaTantosSacrificiosComoSeIndica)
y un test de negativos (testConstructorConCantidadNegativaSaltaElBucle)

|Iteraciones|Valor|Test
|-----------|-----|-----|
|Ninguna|0 y -1|Parametrizado + Negativos|
|Una|1|Parametrizado|
|Dos|2|Parametrizado|
|M|12|Parametrizado|
|n-1, n y n+1|23,24,25||Parametrizado|
