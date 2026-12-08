.data
n1: .word 1
n2: .word 2
n3: .word 3
.bss
a0: .word 0
.text
lw a1,n1
lw a2,n2
lw a3,n3
add a0,a1,a2
add a0,a0,a3