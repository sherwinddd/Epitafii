# Ficha de anotaciones 
### Este archivo mayormente es para explicar correctamente que partes justifican el código. Pese a ser
### opcional, por como hemos hecho los tests quizás algunas cosas eran dificiles de ver directamente pese a estar allí.

***

## Statement Coverage 

TODO

***

## Decision Coverage

### Jugador.puedeJugar

Decisión: `carta != null && hand.contains(carta) && carta.getCost() <= energy && (haRobado || sinCartasQueRobar())`

|Resultado de la decisión|Test|
|-----|-----|
|Verdadero|testPuedeJugarSegunCosteYEnergia (filas con resultado `true`) y testPuedeJugarSinHaberRobadoEsVerdaderoSiNoQuedanCartasQueRobar|
|Falso|testPuedeJugarEsFalsoConCartaNull, testPuedeJugarEsFalsoConCartaQueNoEstaEnLaMano, testPuedeJugarSegunCosteYEnergia (filas con resultado `false`) y testPuedeJugarEsFalsoSiNoSeHaRobado|

### Jugador.sacrificarDelTablero

|Decisión|Verdadero|Falso|
|-----|-----|-----|
|`!haRobado && !sinCartasQueRobar()` (debe robar antes)|testSacrificarSinHaberRobadoLanzaExcepcion|testSacrificarDelTableroRetiraLaCartaYDaEnergia|
|`fila < 0 \|\| fila >= ROWS \|\| col < 0 \|\| col >= COLS`|testSacrificarLanzaExcepcionSiLaCasillaEstaFueraDelTablero|testSacrificarFuncionaEnLasFilasLimiteDelTablero|
|`!esColumnaPropia(col)`|testSacrificarSoloPermiteCartasDeColumnasPropias (casos `false`)|testSacrificarSoloPermiteCartasDeColumnasPropias (casos `true`)|
|`slot.isEmpty()`|testSacrificarCasillaVaciaLanzaExcepcionYNoDaEnergia|testSacrificarDelTableroRetiraLaCartaYDaEnergia|

### Carta.receiveDamage

|Decisión|Verdadero|Falso|
|-----|-----|-----|
|`fil > 3 \|\| fil < 0 \|\| col > 3 \|\| col < 0`|testReceiveDamageLanzaExcepcionConCoordenadasFueraDelTablero|testReceiveDamageAceptaCoordenadasEnLasEsquinasDelTablero|
|`damageTaken < 0`|testReceiveDamageLanzaExcepcionConDañoNegativo|testReceiveDamageRestaVida|
|`vida < 0` (se recorta a 0)|testReceiveDamageFronteraDeLaVida (daño 6 sobre vida 5)|testReceiveDamageFronteraDeLaVida (daño 4 y 5)|

***

## Condition Coverage

### Jugador.puedeJugar

|Condición|Verdadera|Falsa|
|-----|-----|-----|
|`carta != null`|testPuedeJugarSegunCosteYEnergia|testPuedeJugarEsFalsoConCartaNull|
|`hand.contains(carta)`|testPuedeJugarSegunCosteYEnergia|testPuedeJugarEsFalsoConCartaQueNoEstaEnLaMano|
|`carta.getCost() <= energy`|testPuedeJugarSegunCosteYEnergia (coste igual o menor que la energía)|testPuedeJugarSegunCosteYEnergia (coste mayor, por ejemplo coste 1 con energía 0)|
|`haRobado`|testPuedeJugarSegunCosteYEnergia|testPuedeJugarEsFalsoSiNoSeHaRobado|
|`sinCartasQueRobar()`|testPuedeJugarSinHaberRobadoEsVerdaderoSiNoQuedanCartasQueRobar|testPuedeJugarEsFalsoSiNoSeHaRobado|

### Jugador.sacrificarDelTablero

|Condición|Verdadera|Falsa|
|-----|-----|-----|
|`fila < 0`|testSacrificarLanzaExcepcionSiLaCasillaEstaFueraDelTablero (-1,0)|testSacrificarFuncionaEnLasFilasLimiteDelTablero|
|`fila >= ROWS`|testSacrificarLanzaExcepcionSiLaCasillaEstaFueraDelTablero (4,0)|testSacrificarFuncionaEnLasFilasLimiteDelTablero|
|`col < 0`|testSacrificarLanzaExcepcionSiLaCasillaEstaFueraDelTablero (0,-1)|testSacrificarFuncionaEnLasFilasLimiteDelTablero|
|`col >= COLS`|testSacrificarLanzaExcepcionSiLaCasillaEstaFueraDelTablero (0,4)|testSacrificarFuncionaEnLasFilasLimiteDelTablero|
|`!haRobado`|testSacrificarSinHaberRobadoLanzaExcepcion|testSacrificarDelTableroRetiraLaCartaYDaEnergia|
|`!sinCartasQueRobar()`|testSacrificarSinHaberRobadoLanzaExcepcion|testSacrificarSinHaberRobadoEsPosibleSiYaNoQuedanCartasQueRobar|
|`id == JUGADOR_1` (en `esColumnaPropia`)|testSacrificarSoloPermiteCartasDeColumnasPropias (jugador 1)|testSacrificarSoloPermiteCartasDeColumnasPropias (jugador -1)|
|`col <= 1` (J1) / `col >= 2` (J2)|testSacrificarSoloPermiteCartasDeColumnasPropias (columnas propias)|testSacrificarSoloPermiteCartasDeColumnasPropias (columnas del rival)|

### Carta.receiveDamage

|Condición|Verdadera|Falsa|
|-----|-----|-----|
|`fil > 3`|testReceiveDamageLanzaExcepcionConCoordenadasFueraDelTablero (4,0)|testReceiveDamageAceptaCoordenadasEnLasEsquinasDelTablero|
|`fil < 0`|testReceiveDamageLanzaExcepcionConCoordenadasFueraDelTablero (-1,0)|testReceiveDamageAceptaCoordenadasEnLasEsquinasDelTablero|
|`col > 3`|testReceiveDamageLanzaExcepcionConCoordenadasFueraDelTablero (0,4)|testReceiveDamageAceptaCoordenadasEnLasEsquinasDelTablero|
|`col < 0`|testReceiveDamageLanzaExcepcionConCoordenadasFueraDelTablero (0,-1)|testReceiveDamageAceptaCoordenadasEnLasEsquinasDelTablero|
|`damageTaken < 0`|testReceiveDamageLanzaExcepcionConDañoNegativo|testReceiveDamageRestaVida|
|`vida < 0`|testReceiveDamageFronteraDeLaVida (6,0)|testReceiveDamageFronteraDeLaVida (4,1) y (5,0)|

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
|n-1, n y n+1|23,24,25|Parametrizado|
