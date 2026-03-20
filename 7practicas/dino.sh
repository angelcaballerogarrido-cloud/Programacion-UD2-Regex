#!/bin/bash

# --- CONFIGURACIÓN INICIAL ---
ANCHO=30                  # Casillas (cada casilla ocupa 2 caracteres)
VELOCIDAD=0.1             # Velocidad estricta del frame (FPS)
DINO_POS_X=$((ANCHO - 6)) # Dino a la derecha (Efecto Espejo)

# Colores
C_MARRON="\e[38;5;130m"
C_VERDE="\e[32m"
C_RESET="\e[0m"
C_ROJO="\e[31m"
C_CYAN="\e[36m"
C_AMARILLO="\e[33m"

# Sprites
SPRITE_DINO="🦖"
SPRITE_DINO_AGACHADO="🐊"
SPRITE_CACTUS="${C_VERDE}🌵${C_RESET}"
SPRITE_AVE="${C_CYAN}🦇${C_RESET}"

# Variables de estado
obs_x=0
obs_tipo=0 # 0=Cactus (Suelo), 1=Ave (Aire)
puntuacion=0

salto_timer=0
agachado_timer=0
altura_salto=4

# --- FUNCIÓN DE SALIDA ---
function terminar_juego() {
    tput cnorm # Mostrar cursor de nuevo
    echo -e "\n\n\n${C_ROJO}¡GAME OVER!${C_RESET}"
    echo "Te has chocado."
    echo -e "Puntuación final: ${C_AMARILLO}$puntuacion${C_RESET}\n"
    exit
}

# Capturar Ctrl+C para salir limpiamente
trap terminar_juego SIGINT

# Preparar pantalla
tput civis # Ocultar cursor
clear

echo -e "${C_VERDE}--- T-REX BASH EDITION ---${C_RESET}"
echo "Controles:"
echo "  [W] o [ESPACIO] -> Saltar el cactus 🌵"
echo "  [S] (Mantener) -> Agacharse para esquivar el ave 🦇"
echo -e "\nEl juego va de izquierda a derecha."
echo "Pulsa cualquier tecla para empezar..."
read -n 1 -s

clear

# --- BUCLE PRINCIPAL ---
while true; do
    # 1. MOVER OBSTÁCULO (Efecto espejo)
    obs_x=$((obs_x + 1))
    if [ $obs_x -ge $ANCHO ]; then
        obs_x=0
        puntuacion=$((puntuacion + 1))
        obs_tipo=$((RANDOM % 2)) # Aleatorio: 0 o 1
    fi

    # 2. GRAVEDAD Y POSTURA (Temporizadores)
    if [ $salto_timer -gt 0 ]; then
        salto_timer=$((salto_timer - 1))
    fi
    if [ $agachado_timer -gt 0 ]; then
        agachado_timer=$((agachado_timer - 1))
    fi

    # 3. DETECCIÓN DE COLISIONES
    if [ $obs_x -eq $DINO_POS_X ]; then
        if [ $obs_tipo -eq 0 ]; then 
            # Cactus (Suelo): Mueres si no saltas
            if [ $salto_timer -eq 0 ]; then
                terminar_juego
            fi
        else 
            # Ave (Aire): Mueres si saltas o estás de pie
            if [ $salto_timer -gt 0 ] || [ $agachado_timer -eq 0 ]; then
                terminar_juego 
            fi
        fi
    fi

    # 4. DIBUJAR PANTALLA
    tput cup 0 0
    echo -e "${C_CYAN}============================================================${C_RESET}"
    echo -e " PUNTUACIÓN: ${C_VERDE}$puntuacion${C_RESET} | Salto: [W] | Agacharse: Mantener [S]"
    echo -e "${C_CYAN}============================================================${C_RESET}"

    # Línea del Aire
    linea_aire=""
    for ((i=0; i<ANCHO; i++)); do
        char="  " 
        if [ $i -eq $obs_x ] && [ $obs_tipo -eq 1 ]; then
            char="$SPRITE_AVE"
        fi
        if [ $i -eq $DINO_POS_X ] && [ $salto_timer -gt 0 ]; then
            char="$SPRITE_DINO"
        fi
        linea_aire+="$char"
    done
    echo -e "$linea_aire"

    # Línea del Suelo
    linea_suelo=""
    for ((i=0; i<ANCHO; i++)); do
        char="${C_MARRON}__${C_RESET}" 
        if [ $i -eq $obs_x ] && [ $obs_tipo -eq 0 ]; then
            char="$SPRITE_CACTUS"
        fi
        if [ $i -eq $DINO_POS_X ] && [ $salto_timer -eq 0 ]; then
            if [ $agachado_timer -gt 0 ]; then
                char="$SPRITE_DINO_AGACHADO"
            else
                char="$SPRITE_DINO"
            fi
        fi
        linea_suelo+="$char"
    done
    echo -e "$linea_suelo"

    # 5. INPUT Y RENDERIZADO FLUIDO
    sleep $VELOCIDAD
    
    # Recolectar TODAS las teclas pulsadas en este frame
    teclas=""
    while read -s -n 1 -t 0.001 char; do
        teclas="$teclas$char"
    done

    # Procesar lógica de las teclas pulsadas
    if [[ "$teclas" == *"s"* ]]; then
        if [ $salto_timer -eq 0 ]; then
            # Amortiguador: 5 frames (medio segundo) para evitar que se levante 
            # por culpa del retraso nativo del teclado de Windows
            agachado_timer=5 
        fi
    fi

    if [[ "$teclas" == *" "* || "$teclas" == *"w"* ]]; then
        # Solo salta si está en el suelo (puede saltar desde la posición de agachado)
        if [ $salto_timer -eq 0 ]; then
            salto_timer=$altura_salto
            agachado_timer=0 # Al saltar, cancela el agachado automáticamente
        fi
    fi

done
