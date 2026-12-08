.data

blanco: .string " "
x: .string "x"
igual: .string "="
break: .string "\n"
.text
li a1,0
li a3,10
j inicio

print_int:
    li a7,1
    ecall
    ret
    
print_string:
    li a7,4
    ecall
    ret

inicio:
    bucle1:
        li a2,1
        addi a1,a1,1
        la a0,break
        call print_string
        bge a3,a1,bucle2
        j fin
        bucle2:
            mv a0,a1
            call print_int
            la a0,x
            call print_string
            mv a0,a2
            call print_int
            la a0,igual
            call print_string
            mul a0,a1,a2
            call print_int
            la a0,blanco
            call print_string
            addi a2,a2,1
            bge a3,a2,bucle2
            j bucle1
fin:
    li a7,10
    ecall