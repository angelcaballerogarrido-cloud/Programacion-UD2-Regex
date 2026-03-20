#!/bin/bash

# --- COLORES PARA LA INTERFAZ ---
C_VERDE="\e[32m"
C_ROJO="\e[31m"
C_AZUL="\e[34m"
C_RESET="\e[0m"

# --- DEFINICIÓN DE FUNCIONES ---
# En Bash, las funciones reciben los argumentos como $1, $2, etc.

function sumar() {
    local resultado=$(($1 + $2))
    echo -e "Resultado: $1 + $2 = ${C_VERDE}$resultado${C_RESET}"
}

function restar() {
    local resultado=$(($1 - $2))
    echo -e "Resultado: $1 - $2 = ${C_VERDE}$resultado${C_RESET}"
}

function multiplicar() {
    local resultado=$(($1 * $2))
    echo -e "Resultado: $1 x $2 = ${C_VERDE}$resultado${C_RESET}"
}

function dividir() {
    if [ $2 -eq 0 ]; then
        echo -e "${C_ROJO}Error: ¡No puedes dividir por cero!${C_RESET}"
    else
        local resultado=$(($1 / $2))
        local resto=$(($1 % $2))
        echo -e "Resultado: $1 / $2 = ${C_VERDE}$resultado${C_RESET} (Resto: $resto)"
    fi
}

function modulo() {
    # El módulo es el resto de la división
    local resultado=$(($1 % $2))
    echo -e "Resultado: $1 % $2 = ${C_VERDE}$resultado${C_RESET}"
}

function potencia() {
    local resultado=$(($1 ** $2))
    echo -e "Resultado: $1 elevado a $2 = ${C_VERDE}$resultado${C_RESET}"
}

# --- BUCLE PRINCIPAL (MENÚ) ---
while true; do
    echo -e "\n${C_AZUL}--- SUPER CALCULADORA BASH ---${C_RESET}"
    echo "1. Sumar (+)"
    echo "2. Restar (-)"
    echo "3. Multiplicar (*)"
    echo "4. Dividir (/)"
    echo "5. Módulo (%)"
    echo "6. Exponencial (^)"
    echo "0. Salir"
    
    read -p "Elige una opción: " opcion

    # Si elige salir (0), rompemos el bucle antes de pedir números
    if [ "$opcion" == "0" ]; then
        echo "¡Hasta la próxima!"
        break
    fi

    # Validación básica de opción (del 1 al 6)
    if [[ ! "$opcion" =~ ^[1-6]$ ]]; then
        echo -e "${C_ROJO}Opción no válida.${C_RESET}"
        continue
    fi

    # Pedimos los números
    read -p "Introduce el primer número: " num1
    read -p "Introduce el segundo número: " num2

    # Selector de operaciones (case)
    echo "----------------------------"
    case $opcion in
        1) sumar $num1 $num2 ;;
        2) restar $num1 $num2 ;;
        3) multiplicar $num1 $num2 ;;
        4) dividir $num1 $num2 ;;
        5) modulo $num1 $num2 ;;
        6) potencia $num1 $num2 ;;
    esac
    echo "----------------------------"
    
    # Pausa para leer el resultado
    read -p "Presiona Enter para continuar..." dummy
done
