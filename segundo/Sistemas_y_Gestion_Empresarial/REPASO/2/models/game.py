from odoo import api, fields, models
from odoo.exceptions import ValidationError


class RespawnGame(models.Model):
    _name = "respawn.game"
    _description = "Videojuego"

    name = fields.Char(string="Nombre", required=True)
    price = fields.Float(string="Precio")
    stock = fields.Integer(string="Stock", default=0)
    stock_value = fields.Float(string="Valor del stock", compute="_compute_stock_value", store=True)

    @api.depends("price", "stock")
    def _compute_stock_value(self):
        for game in self:
            game.stock_value = game.price * game.stock

    @api.constrains("price", "stock")
    def _check_values(self):
        for game in self:
            if game.price < 0:
                raise ValidationError("El precio no puede ser negativo")
            if game.stock < 0:
                raise ValidationError("El stock no puede ser negativo")
