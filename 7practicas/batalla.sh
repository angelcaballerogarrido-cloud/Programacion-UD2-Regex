#!/bin/bash

# --- CONFIGURACIÓN INICIAL ---
HP_JUGADOR=100
HP_BOSS=100
ULTIMO_RANDOM_JUGADOR=0 # Necesario para el ataque del jefe (Punto 6 del enunciado)

# Colores para que quede "Epico"
ROJO='\033[0;31m'
VERDE='\033[0;32m'
AZUL='\033[0;34m'
NC='\033[0m' # No Color

# 2. Recibir nombres por parámetros
HEROE=${1:-"Aventurero"}  # Si no escribes nada, te llamarás Aventurero
ENEMIGO=${2:-"Rey del Bug"}

clear
echo -e "${ROJO}=============================================${NC}"
echo -e "${ROJO}   LA BATALLA ÉPICA CONTRA EL REY DEL BUG    ${NC}"
echo -e "${ROJO}=============================================${NC}"
echo "Has entrado en la terminal prohibida..."
echo "Frente a ti se alza $ENEMIGO, dispuesto a borrar tu home."

# 3. Elegir clase
echo -e "\nElige tu destino, $HEROE:"
PS3="Selecciona tu clase (1-4): "
select clase in "Paladín" "Mago" "Arquero" "Hacker"; do
    case $clase in
        Paladín) echo "Has elegido el camino de la Luz."; break;;
        Mago) echo "Has elegido el camino de la Sabiduría."; break;;
        Arquero) echo "Has elegido el camino de la Precisión."; break;;
        Hacker) echo "Has elegido el camino del Código."; break;;
        *) echo "Esa no es una clase válida, guerrero.";;
    esac
done

echo -e "\n${ROJO}¡COMIENZA EL COMBATE!${NC}"
sleep 1

# 4. Bucle principal (Mientras ambos sigan vivos)
while [ $HP_JUGADOR -gt 0 ] && [ $HP_BOSS -gt 0 ]; do
    
    echo -e "\n-----------------------------------------------"
    echo -e "${VERDE}$HEROE (Tú): $HP_JUGADOR HP${NC}  vs  ${ROJO}$ENEMIGO: $HP_BOSS HP${NC}"
    echo "-----------------------------------------------"

    # --- 5. TURNO DEL JUGADOR ---
    NUM_SECRETO=$((RANDOM % 11)) # Número entre 0 y 10
    ULTIMO_RANDOM_JUGADOR=$NUM_SECRETO # Guardamos esto para el turno del jefe
    
    read -p "Adivina el número del destino (0-10) para atacar: " NUM_USUARIO

    # Validación: Si no pone número (cadena vacía) -> Castigo
    if [ -z "$NUM_USUARIO" ]; then
        echo -e "${ROJO}¡Has fallado al invocar tu ataque! Te tropiezas y pierdes 1 vida.${NC}"
        HP_JUGADOR=$((HP_JUGADOR - 1))
    else
        # Calcular daño = Distancia entre el secreto y el del usuario
        # En bash abs(a-b) se hace restando y si da negativo, multiplicando por -1
        DIFERENCIA=$((NUM_SECRETO - NUM_USUARIO))
        if [ $DIFERENCIA -lt 0 ]; then
            DIFERENCIA=$((DIFERENCIA * -1))
        fi
        
        DANIO=$DIFERENCIA
        echo -e "El número secreto era $NUM_SECRETO. ¡Has hecho ${AZUL}$DANIO${NC} de daño!"
        HP_BOSS=$((HP_BOSS - DANIO))
    fi

    # Comprobamos si el Jefe ha muerto antes de que ataque
    if [ $HP_BOSS -le 0 ]; then
        break
    fi
    sleep 1

    # --- 6. TURNO DEL JEFE ---
    echo -e "\n${ROJO}¡$ENEMIGO contraataca!${NC}"
    
    NUM_SECRETO_BOSS=$((RANDOM % 11))
    
    # El daño del jefe es la distancia entre SU random y el random ANTERIOR del jugador
    DIFERENCIA_BOSS=$((NUM_SECRETO_BOSS - ULTIMO_RANDOM_JUGADOR))
    if [ $DIFERENCIA_BOSS -lt 0 ]; then
        DIFERENCIA_BOSS=$((DIFERENCIA_BOSS * -1))
    fi
    
    echo "El Rey usa su bug 'NullPointer'. Su número: $NUM_SECRETO_BOSS (vs tu anterior $ULTIMO_RANDOM_JUGADOR)"
    echo -e "¡Te hace ${ROJO}$DIFERENCIA_BOSS${NC} de daño!"
    HP_JUGADOR=$((HP_JUGADOR - DIFERENCIA_BOSS))
    
    sleep 1
done

# FIN DEL JUEGO
echo -e "\n============================================="
if [ $HP_JUGADOR -gt 0 ]; then
    echo -e "${VERDE}¡VICTORIA! $ENEMIGO ha sido depurado.${NC}"
    echo "$HEROE recupera el control del sistema."
else
    echo -e "${ROJO}DERROTA... Tu pantalla se funde a negro.${NC}"
    echo "$ENEMIGO reina sobre tus archivos."
fi
echo -e "============================================="
